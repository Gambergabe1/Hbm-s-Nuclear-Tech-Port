package com.hbm.entity.projectile;

import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.gun.DartGunItem;
import com.hbm.gun.EnergyGunItem;
import com.hbm.gun.Gun;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Whatever comes out of a gun; what it does depends on the {@link Ammunition} it was. */
public class BulletEntity extends Projectile implements IEntityWithComplexSpawn {
    private static final TagKey<Block> CUT_BY_SAW_BLADES = HbmTags.modBlock("cut_by_saw_blades");
    private static final double HIT_MARGIN = 0.3D;
    private static final double GUIDED_RANGE = 200.0D;
    private static final double GUIDED_DISTANCE = 100.0D;
    private static final double TRAIL_SPACING = 0.75D;
    private static final int MAX_TRAIL = 16;
    /** In ticks, so that it does not go off in the barrel. */
    private static final int FUSE_DELAY = 5;
    /** What is smaller does not set off a proximity fuse. */
    private static final double FUSE_SIZE = 0.5D;

    private Item ammo = Items.AIR;
    /** What it is if it is not made of an item. */
    @Nullable
    private ResourceKey<Ammunition> projectile;
    private Item gun = Items.AIR;
    private boolean secondary;
    /** How much energy has gone into it; only known to the server. */
    private int charge;
    /** Replaces the damage of the ammunition unless it is negative; only known to the server. */
    private float damage = -1.0F;
    private int age;
    @Nullable
    private Entity target;
    private final Set<Integer> struck = new HashSet<>();

    public BulletEntity(EntityType<? extends BulletEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** @param gun what fired it, or air if nothing did */
    public BulletEntity(Level level, @Nullable Entity owner, Item ammo, Item gun, boolean secondary) {
        this(HbmEntityTypes.BULLET.get(), level);
        setOwner(owner);
        this.ammo = ammo;
        this.gun = gun;
        this.secondary = secondary;
    }

    public BulletEntity(Level level, @Nullable Entity owner, ResourceKey<Ammunition> projectile) {
        this(level, owner, Items.AIR, Items.AIR, false);
        this.projectile = projectile;
    }

    public void setCharge(int charge) {
        this.charge = charge;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float damage(Ammunition ammunition) {
        return damage < 0.0F ? ammunition.damage().sample(random) : damage;
    }

    public Item gun() {
        return gun;
    }

    /** Null if a data pack has taken away what it was made of. */
    @Nullable
    public Ammunition ammunition() {
        if (projectile != null) {
            return registryAccess().registryOrThrow(Ammunition.PROJECTILES).get(projectile);
        }
        Ammunition ammunition = Gun.ammunition(ammo);
        if (ammunition != null && charge > 0 && ammo instanceof EnergyGunItem energyGun) {
            return energyGun.charged(ammunition, charge);
        }
        Gun properties = gun == Items.AIR ? null : Gun.of(new ItemStack(gun));
        if (ammunition == null || properties == null) {
            return ammunition;
        }
        Gun.Mode mode = secondary ? properties.secondary().orElse(properties.primary()) : properties.primary();
        return ammunition.with(mode.modifiers());
    }

    public void launch(Vec3 from, Vec3 direction, float speed, float spread) {
        launch(from, direction.normalize().add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread).scale(speed));
    }

    public void launch(Vec3 from, Vec3 motion) {
        setDeltaMovement(motion);
        face(motion);
        yRotO = getYRot();
        xRotO = getXRot();
        moveTo(from.x, from.y, from.z, getYRot(), getXRot());
    }

    private void face(Vec3 motion) {
        setYRot((float) (Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG));
        setXRot((float) (Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        Ammunition ammunition = ammunition();
        if (ammunition == null) {
            discard();
            return;
        }
        super.tick();
        Ammunition.Flight flight = ammunition.flight();
        Vec3 from = position();
        Vec3 to = from.add(getDeltaMovement().scale(flight.velocity()));
        // Whatever freezes its surroundings does not get through water.
        ClipContext.Fluid fluid = ammunition.impact().freezes() > 0 ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
        BlockHitResult wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, fluid, this));
        boolean blocked = wall.getType() != HitResult.Type.MISS;
        if (level() instanceof ServerLevel level) {
            if (strikeCreatures(level, ammunition, from, blocked ? wall.getLocation() : to)) {
                return;
            }
            if (blocked && !ricochet(level, ammunition, wall)) {
                setPos(wall.getLocation());
                BulletImpact.apply(level, this, ammunition, wall.getLocation(), wall.getBlockPos());
                discard();
                return;
            }
        } else if (blocked) {
            // Whether it bounces off or not is up to the server.
            setPos(wall.getLocation());
            leaveTrail(ammunition, from);
            return;
        }
        if (!blocked) {
            setPos(to);
            setDeltaMovement(getDeltaMovement().scale(1.0F - flight.drag()).add(0.0D, -flight.gravity(), 0.0D));
        }
        if (level() instanceof ServerLevel level) {
            steer(level, flight);
            flight.volley().filter(volley -> age % volley.interval() == volley.interval() / 2).ifPresent(volley -> shootAround(level, volley));
            if (flight.fuse() > 0.0F && age >= FUSE_DELAY && isNearCreature(level, flight.fuse())) {
                BulletImpact.apply(level, this, ammunition, position(), blockPosition());
                discard();
                return;
            }
            if (flight.split().isPresent() && age == flight.split().get().after()) {
                BulletImpact.split(level, this, flight.split().get());
                discard();
                return;
            }
        } else {
            leaveTrail(ammunition, from);
        }
        face(getDeltaMovement());
        if (++age > flight.lifetime()) {
            discard();
        }
    }

    private void shootAround(ServerLevel level, Ammunition.Volley volley) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(volley.range()), this::canHitEntity)) {
            BulletImpact.fire(level, getOwner(), volley.projectile(), position(), player.getEyePosition().subtract(position()), volley.speed(), volley.spread());
        }
    }

    private boolean isNearCreature(ServerLevel level, float distance) {
        return !level.getEntities(this, getBoundingBox().inflate(distance), entity -> canHitEntity(entity) && entity.getBoundingBox().getSize() >= FUSE_SIZE).isEmpty();
    }

    /** Returns whether the projectile is gone. */
    private boolean strikeCreatures(ServerLevel level, Ammunition ammunition, Vec3 from, Vec3 to) {
        AABB path = new AABB(from, to).inflate(1.0D);
        List<Entity> hit = level.getEntities(this, path, entity -> {
            AABB box = entity.getBoundingBox().inflate(HIT_MARGIN);
            return canHitEntity(entity) && !struck.contains(entity.getId()) && (box.contains(from) || box.clip(from, to).isPresent());
        });
        hit.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(from)));
        for (Entity entity : hit) {
            Vec3 where = entity.getBoundingBox().inflate(HIT_MARGIN).clip(from, to).orElse(from);
            struck.add(entity.getId());
            BulletImpact.strike(level, this, ammunition, entity);
            if (gun instanceof DartGunItem && getOwner() instanceof ServerPlayer shooter && entity instanceof ServerPlayer victim) {
                DartGunItem.track(shooter, victim);
            }
            if (!ammunition.flight().pierces()) {
                setPos(where);
                BulletImpact.apply(level, this, ammunition, where, entity.blockPosition());
                discard();
                return true;
            }
        }
        return false;
    }

    private boolean ricochet(ServerLevel level, Ammunition ammunition, BlockHitResult wall) {
        Ammunition.Ricochet ricochet = ammunition.flight().ricochet().orElse(null);
        if (ricochet == null) {
            return false;
        }
        Vec3 motion = getDeltaMovement();
        Vec3 normal = Vec3.atLowerCornerOf(wall.getDirection().getNormal());
        double angle = Math.toDegrees(Math.asin(Mth.clamp(Math.abs(motion.normalize().dot(normal)), 0.0D, 1.0D)));
        if (random.nextFloat() >= ricochet.steepChance() && (angle > ricochet.angle() || random.nextFloat() >= ricochet.chance())) {
            return false;
        }
        if (ricochet.cuts() && level.getBlockState(wall.getBlockPos()).is(CUT_BY_SAW_BLADES)) {
            level.destroyBlock(wall.getBlockPos(), false, this);
        }
        setPos(wall.getLocation().add(normal.scale(0.01D)));
        setDeltaMovement(motion.subtract(normal.scale(2.0D * motion.dot(normal))).scale(ricochet.speed()));
        Holder<SoundEvent> sound = ricochet.sound().orElseGet(() -> BuiltInRegistries.SOUND_EVENT.wrapAsHolder(HbmSoundEvents.WEAPON_RICOCHET));
        level.playSound(null, getX(), getY(), getZ(), sound, SoundSource.HOSTILE, 0.25F, 1.0F);
        struck.clear();
        hasImpulse = true;
        return true;
    }

    private void steer(ServerLevel level, Ammunition.Flight flight) {
        Vec3 destination = null;
        if (flight.homing().isPresent()) {
            if (target == null || !target.isAlive()) {
                target = findTarget(level, flight.homing().get());
            }
            destination = target == null ? null : target.getBoundingBox().getCenter();
        } else if (flight.guided() && getOwner() instanceof LivingEntity shooter && distanceToSqr(shooter) < GUIDED_DISTANCE * GUIDED_DISTANCE) {
            destination = aim(shooter);
        }
        if (destination == null || destination.distanceToSqr(position()) < 1.0D) {
            return;
        }
        setDeltaMovement(destination.subtract(position()).normalize().scale(getDeltaMovement().length()));
        hasImpulse = true;
    }

    private Vec3 aim(LivingEntity shooter) {
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(shooter, entity -> entity != this && !entity.isSpectator() && entity.isPickable(), GUIDED_RANGE);
        return hit instanceof EntityHitResult entity ? entity.getEntity().getBoundingBox().getCenter() : hit.getLocation();
    }

    @Nullable
    private Entity findTarget(ServerLevel level, Ammunition.Homing homing) {
        Entity best = null;
        double closest = homing.angle();
        Vec3 motion = getDeltaMovement().normalize();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(homing.range()), this::canHitEntity)) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 path = center.subtract(position());
            double angle = Math.toDegrees(Math.acos(Mth.clamp(motion.dot(path.normalize()), -1.0D, 1.0D)));
            if (path.lengthSqr() < homing.range() * homing.range() && angle < closest && !isObstructed(level, center)) {
                best = entity;
                closest = angle;
            }
        }
        return best;
    }

    private boolean isObstructed(ServerLevel level, Vec3 point) {
        return level.clip(new ClipContext(position(), point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity != getOwner() && !(entity instanceof BulletEntity) && super.canHitEntity(entity);
    }

    private void leaveTrail(Ammunition ammunition, Vec3 from) {
        Vec3 path = position().subtract(from);
        int steps = Mth.clamp((int) (path.length() / TRAIL_SPACING), 1, MAX_TRAIL);
        boolean rocket = ammunition.look().shape() == Ammunition.Shape.ROCKET || ammunition.look().shape() == Ammunition.Shape.SAW_BLADE;
        for (int i = 0; i < steps; i++) {
            Vec3 point = from.add(path.scale((double) i / steps));
            ammunition.flight().particle().ifPresent(particle -> level().addParticle(particle, point.x, point.y, point.z, 0.0D, 0.0D, 0.0D));
            if (rocket) {
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, point.x, point.y, point.z, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** The server only ever corrects where it is, which has to take effect at once. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        setPos(x, y, z);
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        setDeltaMovement(x, y, z);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0D * 128.0D;
    }

    /** Leaves the world with the chunk it is in; nobody misses it. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("ammo", BuiltInRegistries.ITEM.getKey(ammo).toString());
        if (projectile != null) {
            tag.putString("projectile", projectile.location().toString());
        }
        tag.putInt("age", age);
        tag.putFloat("damage", damage);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("ammo"));
        ammo = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        ResourceLocation projectileId = tag.contains("projectile") ? ResourceLocation.tryParse(tag.getString("projectile")) : null;
        projectile = projectileId == null ? null : ResourceKey.create(Ammunition.PROJECTILES, projectileId);
        age = tag.getInt("age");
        damage = tag.contains("damage") ? tag.getFloat("damage") : -1.0F;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(BuiltInRegistries.ITEM.getId(ammo));
        buffer.writeVarInt(BuiltInRegistries.ITEM.getId(gun));
        buffer.writeBoolean(secondary);
        buffer.writeNullable(projectile, FriendlyByteBuf::writeResourceKey);
        buffer.writeVec3(getDeltaMovement());
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        ammo = BuiltInRegistries.ITEM.byId(buffer.readVarInt());
        gun = BuiltInRegistries.ITEM.byId(buffer.readVarInt());
        secondary = buffer.readBoolean();
        projectile = buffer.readNullable(data -> data.readResourceKey(Ammunition.PROJECTILES));
        setDeltaMovement(buffer.readVec3());
        face(getDeltaMovement());
        yRotO = getYRot();
        xRotO = getXRot();
    }
}
