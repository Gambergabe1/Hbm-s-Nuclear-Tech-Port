package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.missile.Missile;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** Any item with an entry in the {@code missiles} data map, launched. It climbs as high as its target is far away. */
public class MissileEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.FLOAT);

    /** What interceptors go after, other interceptors aside. */
    private static final TagKey<EntityType<?>> MISSILES = HbmTags.modEntityType("missiles");
    private static final int TICKET_LIFETIME = 300;
    private static final TicketType<Unit> KEEP_FLYING = TicketType.create("hbm_missile", (a, b) -> 0, TICKET_LIFETIME);
    private static final int TICKING_DISTANCE = 2;
    /** For how many ticks ahead it loads the chunks on its way. */
    private static final int LOOKAHEAD = 20;

    private static final double INITIAL_MOTION = 2.0D;
    private static final double SPEED_PER_TICK = 0.005D;
    private static final double MAX_SPEED = 5.0D;
    /** Its warhead is not armed before that, in ticks. */
    private static final int ARMING_TIME = 100;
    private static final double SPLIT_HEIGHT = 300.0D;
    private static final float DISMANTLED_BLAST = 5.0F;
    private static final double DEBRIS_SPREAD = 0.25D;
    private static final int LAUNCH_SMOKE_TICKS = 10;

    private static final double INTERCEPTOR_MOTION = 1.5D;
    private static final double INTERCEPTOR_ACCELERATION = 0.1D;
    private static final double INTERCEPTOR_MAX_SPEED = 10.0D;
    private static final int INTERCEPTOR_ACTIVATION = 40;
    private static final int INTERCEPTOR_LIFETIME = 600;
    private static final int CEILING = 5000;

    private int age;
    private int targetX;
    private int targetZ;
    /** How much its motion changes along the way, depending on the distance. */
    private double steering;
    private Vec3 heading = Vec3.ZERO;
    /** Where it goes; multiplied with its speed, that is how far it gets per tick. */
    private Vec3 motion = new Vec3(0.0D, INITIAL_MOTION, 0.0D);
    private double speed;
    private float damage;
    @Nullable
    private Entity prey;

    public MissileEntity(EntityType<? extends MissileEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static MissileEntity launch(ServerLevel level, Vec3 from, ItemStack stack, int targetX, int targetZ) {
        MissileEntity missile = new MissileEntity(HbmEntityTypes.MISSILE.get(), level);
        missile.setPos(from);
        missile.entityData.set(ITEM, stack.copyWithCount(1));
        missile.targetX = targetX;
        missile.targetZ = targetZ;
        Vec3 way = new Vec3(targetX + 0.5D - from.x, 0.0D, targetZ + 0.5D - from.z);
        missile.steering = 1.0D / Math.max(1.0D, way.length());
        missile.heading = way.normalize();
        missile.setXRot(90.0F);
        missile.setYRot((float) Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG);
        missile.xRotO = missile.getXRot();
        missile.yRotO = missile.getYRot();
        level.addFreshEntity(missile);
        return missile;
    }

    /** Null if a data pack has taken away what made it one. */
    @Nullable
    public Missile missile() {
        return Missile.of(entityData.get(ITEM));
    }

    public ItemStack getItem() {
        return entityData.get(ITEM);
    }

    public int getTargetX() {
        return targetX;
    }

    public int getTargetZ() {
        return targetZ;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEM, ItemStack.EMPTY);
        builder.define(SPEED, 0.0F);
    }

    @Override
    public void tick() {
        baseTick();
        age++;
        Missile missile = missile();
        if (!(level() instanceof ServerLevel level)) {
            if (missile != null) {
                smoke();
            }
            return;
        }
        if (missile == null) {
            discard();
            return;
        }
        if (missile.interceptor().isPresent()) {
            chase(level, missile.interceptor().get());
        } else {
            if (missile.burnTime().isPresent() && age > missile.burnTime().get()) {
                fall();
            } else {
                steer(missile);
            }
        }
        if (isRemoved()) {
            return;
        }
        Vec3 from = position();
        Vec3 way = motion.scale(speed);
        Vec3 to = from.add(way);
        keepFlying(level, to, way);
        entityData.set(SPEED, (float) speed);
        setDeltaMovement(way);
        setXRot((float) Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
        if (motion.horizontalDistanceSqr() > 1.0E-8D) {
            setYRot((float) Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG);
        }
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            setPos(hit.getLocation());
            comeDown(level, missile);
        } else if (to.y < level.getMinBuildHeight()) {
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(to));
            setPos(Vec3.atBottomCenterOf(surface));
            comeDown(level, missile);
        } else {
            setPos(to);
            missile.split().filter(split -> split.early() ? motion.y <= 0.0D : motion.y < -1.0D && getY() < SPLIT_HEIGHT).ifPresent(split -> breakUp(level, split));
        }
    }

    static void keepLoaded(ServerLevel level, Vec3 pos) {
        level.getChunkSource().addRegionTicket(KEEP_FLYING, new ChunkPos(BlockPos.containing(pos)), TICKING_DISTANCE, Unit.INSTANCE);
    }

    private void keepFlying(ServerLevel level, Vec3 to, Vec3 way) {
        keepLoaded(level, to);
        keepLoaded(level, to.add(way.scale(LOOKAHEAD)));
    }

    private void steer(Missile missile) {
        Vec3 turn = heading.scale(steering * speed);
        double climb = motion.y - 2.0D * steering * speed;
        // It tilts towards its target for the first half of its way and brakes for the other.
        motion = (climb > 0.0D ? motion.add(turn) : motion.subtract(turn)).with(Direction.Axis.Y, climb);
        speed = Math.min(MAX_SPEED, speed + SPEED_PER_TICK * missile.acceleration());
    }

    /** Nothing is left that could push it. */
    private void fall() {
        motion = new Vec3(motion.x * 0.99D, motion.y > -1.5D ? motion.y - 0.05D : motion.y, motion.z * 0.99D);
    }

    private void chase(ServerLevel level, Missile.Interceptor interceptor) {
        speed = Math.min(INTERCEPTOR_MAX_SPEED, speed + INTERCEPTOR_ACCELERATION);
        if (age > INTERCEPTOR_LIFETIME || getY() > CEILING) {
            discard();
            return;
        }
        if (age < INTERCEPTOR_ACTIVATION) {
            motion = new Vec3(0.0D, INTERCEPTOR_MOTION, 0.0D);
            return;
        }
        if (prey == null || prey.isRemoved()) {
            prey = findPrey(level, interceptor);
        }
        if (prey == null) {
            return;
        }
        Vec3 position = prey.getBoundingBox().getCenter();
        double distance = position.distanceTo(position());
        if (distance < interceptor.radius()) {
            burst(level, interceptor);
            return;
        }
        Vec3 predicted = position.add(prey.getDeltaMovement().scale(distance / (INTERCEPTOR_MOTION * speed)));
        Vec3 direction = predicted.subtract(position());
        if (direction.lengthSqr() > 1.0E-6D) {
            motion = direction.normalize().scale(INTERCEPTOR_MOTION);
        }
    }

    @Nullable
    private Entity findPrey(ServerLevel level, Missile.Interceptor interceptor) {
        Entity closest = null;
        double closestDistance = Double.MAX_VALUE;
        AABB area = new AABB(position(), position()).inflate(interceptor.range(), CEILING, interceptor.range());
        for (Entity entity : level.getEntities(this, area, entity -> entity.getType().is(MISSILES) && entity.isAlive() && !isInterceptor(entity))) {
            double distance = distanceToSqr(entity);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = entity;
            }
        }
        return closest;
    }

    private static boolean isInterceptor(Entity entity) {
        return entity instanceof MissileEntity other && other.missile() != null && other.missile().interceptor().isPresent();
    }

    private void burst(ServerLevel level, Missile.Interceptor interceptor) {
        discard();
        ExplosionLarge.spawnParticles(level, getX(), getY(), getZ(), ExplosionLarge.cloudFunction((int) interceptor.damage()));
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), getSoundSource(), 16.0F, 0.9F);
        DamageSource source = level.damageSources().explosion(this, null);
        for (Entity target : level.getEntities(this, new AABB(position(), position()).inflate(interceptor.radius()))) {
            double distance = target.getBoundingBox().getCenter().distanceTo(position());
            if (distance <= interceptor.radius()) {
                target.hurt(source, interceptor.damage() * interceptor.radius() / (float) Math.max(1.0D, distance));
            }
        }
    }

    private void comeDown(ServerLevel level, Missile missile) {
        discard();
        if (age > ARMING_TIME) {
            missile.warhead().goOff(level, this, position(), motion);
        } else {
            scatterDebris(level, missile);
        }
    }

    private void breakUp(ServerLevel level, Missile.Split split) {
        discard();
        ExplosionLarge.spawnParticles(level, getX(), getY(), getZ(), ExplosionLarge.cloudFunction(split.count()));
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), getSoundSource(), 16.0F, 0.9F);
        for (int i = 0; i < split.count(); i++) {
            Vec3 stray = new Vec3(random.nextGaussian(), split.early() ? 0.0D : random.nextGaussian(), random.nextGaussian()).scale(split.spread());
            Vec3 along = split.early() ? motion.scale(random.nextDouble() + 0.5D) : motion;
            if (split.early()) {
                BombletEntity.release(level, position(), along.add(stray), split.into(), heading.scale(-steering).subtract(0.0D, 2.0D * steering, 0.0D));
            } else {
                BombletEntity.release(level, position(), along.add(stray), split.into(), new Vec3(0.0D, -split.into().gravity(), 0.0D));
            }
        }
    }

    private void scatterDebris(ServerLevel level, Missile missile) {
        for (Missile.Debris debris : missile.debris()) {
            int count = random.nextInt(debris.count() + 1);
            for (int i = 0; i < count; i++) {
                var piece = spawnAtLocation(new ItemStack(debris.item()));
                if (piece != null) {
                    piece.setDeltaMovement(
                        motion.x + random.nextGaussian() * DEBRIS_SPREAD, motion.y * 0.25D + random.nextGaussian() * DEBRIS_SPREAD, motion.z + random.nextGaussian() * DEBRIS_SPREAD);
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Missile missile = missile();
        if (isInvulnerableTo(source) || missile == null || isRemoved()) {
            return false;
        }
        if (level() instanceof ServerLevel level) {
            damage += amount;
            markHurt();
            if (damage >= missile.health()) {
                discard();
                level.explode(null, getX(), getY(), getZ(), DISMANTLED_BLAST, Level.ExplosionInteraction.TNT);
                ExplosionLarge.spawnParticles(level, getX(), getY(), getZ(), ExplosionLarge.cloudFunction((int) DISMANTLED_BLAST));
                ExplosionLarge.spawnShrapnels(level, getX(), getY(), getZ(), ExplosionLarge.shrapnelFunction((int) DISMANTLED_BLAST));
                scatterDebris(level, missile);
            }
        }
        return true;
    }

    private void smoke() {
        if (age < LAUNCH_SMOKE_TICKS) {
            for (int i = 0; i < 15; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                level().addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, getX(), getY(), getZ(), Math.cos(angle) * 0.75D, 0.0D, Math.sin(angle) * 0.75D);
            }
            return;
        }
        Vec3 direction = Vec3.directionFromRotation(-getXRot(), -getYRot());
        int puffs = Mth.clamp(Mth.ceil(entityData.get(SPEED) * 2.0F), 1, 10);
        Vec3 way = position().subtract(xOld, yOld, zOld);
        for (int i = 0; i < puffs; i++) {
            Vec3 pos = position().subtract(way.scale((double) i / puffs));
            level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, true, pos.x, pos.y, pos.z, direction.x * -0.2D, direction.y * -0.2D, direction.z * -0.2D);
            level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, pos.x, pos.y, pos.z, direction.x * -0.3D, direction.y * -0.3D, direction.z * -0.3D);
        }
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(ITEM, ItemStack.parseOptional(registryAccess(), tag.getCompound("item")));
        age = tag.getInt("age");
        targetX = tag.getInt("targetX");
        targetZ = tag.getInt("targetZ");
        steering = tag.getDouble("steering");
        heading = new Vec3(tag.getDouble("headingX"), 0.0D, tag.getDouble("headingZ"));
        motion = new Vec3(tag.getDouble("motionX"), tag.getDouble("motionY"), tag.getDouble("motionZ"));
        speed = tag.getDouble("speed");
        damage = tag.getFloat("damage");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("item", getItem().saveOptional(registryAccess()));
        tag.putInt("age", age);
        tag.putInt("targetX", targetX);
        tag.putInt("targetZ", targetZ);
        tag.putDouble("steering", steering);
        tag.putDouble("headingX", heading.x);
        tag.putDouble("headingZ", heading.z);
        tag.putDouble("motionX", motion.x);
        tag.putDouble("motionY", motion.y);
        tag.putDouble("motionZ", motion.z);
        tag.putDouble("speed", speed);
        tag.putFloat("damage", damage);
    }
}
