package com.hbm.entity.effect;

import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Somebody brought a satellite down. It takes its time, but there is no way to stop it. */
public final class FallingSatelliteEntity extends AbstractExplosionEntity {
    private static final double HEIGHT = 600.0D;
    private static final double SPEED = 0.5D;
    private static final int CHIME_INTERVAL = 100;
    private static final float CHIME_VOLUME = 10_000.0F;

    private int radius = 600;

    public FallingSatelliteEntity(EntityType<? extends FallingSatelliteEntity> type, Level level) {
        super(type, level);
    }

    public static void bringDown(ServerLevel level, int x, int z, int radius) {
        FallingSatelliteEntity satellite = new FallingSatelliteEntity(HbmEntityTypes.FALLING_SATELLITE.get(), level);
        satellite.setPos(x + 0.5D, HEIGHT, z + 0.5D);
        satellite.radius = radius;
        keepTicking(level, satellite.chunkPosition());
        level.addFreshEntity(satellite);
    }

    /** The client moves it on its own, as it is the same all the way down. */
    @Override
    public void tick() {
        setOldPosAndRot();
        setPos(getX(), getY() - SPEED, getZ());
        super.tick();
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (tickCount % CHIME_INTERVAL == 0) {
            level.playSound(null, getX(), getY(), getZ(), HbmSoundEvents.ALARM_CHIME, SoundSource.HOSTILE, CHIME_VOLUME, 1.0F);
        }
        BlockPos pos = blockPosition();
        if (getY() < level.getMinBuildHeight() || level.isLoaded(pos) && !level.getBlockState(pos).isAir()) {
            discard();
            SatelliteImpactEntity.strike(level, new Vec3(getX(), Math.max(getY(), level.getMinBuildHeight()), getZ()), radius);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        tickCount = tag.getInt("age");
        radius = tag.getInt("radius");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("age", tickCount);
        tag.putInt("radius", radius);
    }
}
