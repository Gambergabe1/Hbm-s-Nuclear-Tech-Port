package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.satellite.Satellites;

import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/** Carries a satellite into its orbit, or a capsule with cargo to a place far away. */
public final class SoyuzEntity extends Entity {
    public static final double ORBIT = 600.0D;
    private static final EntityDataAccessor<ItemStack> ROCKET = SynchedEntityData.defineId(SoyuzEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final double ACCELERATION = 0.00025D;
    private static final double MAX_SPEED = 2.0D;
    private static final double EXHAUST_RADIUS = 5.0D;
    private static final double EXHAUST_LENGTH = 15.0D;
    private static final float EXHAUST_DAMAGE = 100.0F;
    private static final int BURN_SECONDS = 15;
    private static final double BOOSTER_DISTANCE = 2.75D;
    private static final int KEEP_LOADED_INTERVAL = 10;
    private static final float VOLUME = 100.0F;

    private double acceleration;
    private NonNullList<ItemStack> payload = NonNullList.withSize(SoyuzCapsuleEntity.PAYLOAD_SIZE, ItemStack.EMPTY);
    /** Nothing if it carries a satellite. */
    private Optional<MissileTarget> target = Optional.empty();
    private boolean heard;

    public SoyuzEntity(EntityType<? extends SoyuzEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /**
     * @param payload the satellite, or what goes into the capsule
     * @param target  where to drop a capsule
     */
    public static void launch(ServerLevel level, Vec3 pos, ItemStack rocket, List<ItemStack> payload, Optional<MissileTarget> target) {
        SoyuzEntity soyuz = new SoyuzEntity(HbmEntityTypes.SOYUZ.get(), level);
        soyuz.setPos(pos);
        soyuz.entityData.set(ROCKET, rocket.copyWithCount(1));
        for (int slot = 0; slot < Math.min(payload.size(), soyuz.payload.size()); slot++) {
            soyuz.payload.set(slot, payload.get(slot));
        }
        soyuz.target = target;
        level.addFreshEntity(soyuz);
    }

    public ItemStack getRocket() {
        return entityData.get(ROCKET);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ROCKET, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            exhaust(0.0D, 0.0D);
            exhaust(BOOSTER_DISTANCE, 0.0D);
            exhaust(-BOOSTER_DISTANCE, 0.0D);
            exhaust(0.0D, BOOSTER_DISTANCE);
            exhaust(0.0D, -BOOSTER_DISTANCE);
            return;
        }
        double speed = getDeltaMovement().y;
        if (speed < MAX_SPEED) {
            acceleration += ACCELERATION;
            speed += acceleration;
        }
        setDeltaMovement(0.0D, speed, 0.0D);
        setPos(getX(), getY() + speed, getZ());
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
        }
        roast(level);
        if (getY() > ORBIT) {
            deploy(level);
            discard();
        }
    }

    private void exhaust(double x, double z) {
        for (int i = 0; i < 2; i++) {
            level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, getX() + x, getY(), getZ() + z, random.nextGaussian() * 0.05D, -0.75D + random.nextDouble() * 0.5D, random.nextGaussian() * 0.05D);
        }
        level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, getX() + x, getY(), getZ() + z, random.nextGaussian() * 0.03D, -0.3D, random.nextGaussian() * 0.03D);
    }

    private void roast(ServerLevel level) {
        AABB area = new AABB(getX() - EXHAUST_RADIUS, getY() - EXHAUST_LENGTH, getZ() - EXHAUST_RADIUS, getX() + EXHAUST_RADIUS, getY(), getZ() + EXHAUST_RADIUS);
        for (Entity victim : level.getEntities(this, area)) {
            victim.igniteForSeconds(BURN_SECONDS);
            victim.hurt(level.damageSources().source(HbmDamageTypes.EXHAUST), EXHAUST_DAMAGE);
            if (victim instanceof ServerPlayer player) {
                if (!heard) {
                    heard = true;
                    level.playSound(null, getX(), getY(), getZ(), HbmSoundEvents.ALARM_SOYUZED, SoundSource.NEUTRAL, VOLUME, 1.0F);
                }
                HbmAdvancements.award(player, "soyuz");
            }
        }
    }

    private void deploy(ServerLevel level) {
        if (target.isPresent()) {
            SoyuzCapsuleEntity.drop(level, target.get(), getRocket(), payload);
            return;
        }
        ItemStack load = payload.getFirst();
        if (load.is(HbmItems.FLAME_PONY.get())) {
            ExplosionLarge.spawnTracers(level, getX(), getY(), getZ(), 25);
            level.players().forEach(player -> HbmAdvancements.award(player, "space"));
        }
        Satellites.launch(level, load, position());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 700.0D * 700.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(ROCKET, ItemStack.parseOptional(registryAccess(), tag.getCompound("rocket")));
        payload = NonNullList.withSize(SoyuzCapsuleEntity.PAYLOAD_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, payload, registryAccess());
        target = tag.contains("target") ? MissileTarget.CODEC.parse(NbtOps.INSTANCE, tag.get("target")).result() : Optional.empty();
        acceleration = tag.getDouble("acceleration");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("rocket", getRocket().saveOptional(registryAccess()));
        ContainerHelper.saveAllItems(tag, payload, registryAccess());
        target.flatMap(target -> MissileTarget.CODEC.encodeStart(NbtOps.INSTANCE, target).result()).ifPresent(target -> tag.put("target", target));
        tag.putDouble("acceleration", acceleration);
    }
}
