package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What a carrier rocket has dropped. It comes down somewhere around the launch pad. */
public final class RocketBoosterEntity extends Entity {
    private static final double GRAVITY = 0.015D;
    private static final double MAX_FALL_SPEED = 1.5D;
    private static final double DRAG = 0.995D;
    private static final float CRASH_STRENGTH = 10.0F;
    private static final int KEEP_LOADED_INTERVAL = 10;

    public RocketBoosterEntity(EntityType<? extends RocketBoosterEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void drop(ServerLevel level, Vec3 pos, Vec3 motion) {
        RocketBoosterEntity booster = new RocketBoosterEntity(HbmEntityTypes.ROCKET_BOOSTER.get(), level);
        booster.setPos(pos);
        booster.setDeltaMovement(motion);
        booster.pointAlong(motion);
        booster.setOldPosAndRot();
        level.addFreshEntity(booster);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, true, getX(), getY() - 0.25D, getZ(), 0.0D, -0.2D, 0.0D);
            return;
        }
        Vec3 motion = getDeltaMovement();
        setPos(position().add(motion));
        motion = new Vec3(motion.x * DRAG, Math.max(-MAX_FALL_SPEED, motion.y - GRAVITY), motion.z * DRAG);
        setDeltaMovement(motion);
        pointAlong(motion);
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
        }
        BlockPos pos = blockPosition();
        if (pos.getY() < level.getMinBuildHeight()) {
            discard();
        } else if (!level.getBlockState(pos).isAir()) {
            discard();
            ExplosionLarge.explodeFire(level, getX(), getY(), getZ(), CRASH_STRENGTH, true, false, true);
        }
    }

    private void pointAlong(Vec3 motion) {
        setYRot((float) Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG);
        setXRot((float) Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
