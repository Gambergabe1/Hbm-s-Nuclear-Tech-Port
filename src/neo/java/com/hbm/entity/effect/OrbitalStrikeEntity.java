package com.hbm.entity.effect;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The laser of a satellite. It takes a moment until the place that it is aimed at blows up. */
public final class OrbitalStrikeEntity extends AbstractExplosionEntity {
    public static final int DURATION = 60;
    private static final int SPARKS = 100;
    private static final float VOLUME = 25.0F;

    private int radius = 40;

    public OrbitalStrikeEntity(EntityType<? extends OrbitalStrikeEntity> type, Level level) {
        super(type, level);
    }

    public static void aimAt(ServerLevel level, BlockPos pos, int radius) {
        OrbitalStrikeEntity strike = new OrbitalStrikeEntity(HbmEntityTypes.ORBITAL_STRIKE.get(), level);
        strike.setPos(Vec3.atBottomCenterOf(pos));
        strike.radius = radius;
        level.addFreshEntity(strike);
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (tickCount < DURATION) {
            return;
        }
        discard();
        NuclearExplosionEntity.detonate(level, position(), radius, false, false);
        MushroomCloudEntity.spawn(level, position(), radius);
        ExplosionLarge.spawnShock(level, getX(), getY() + 2.0D, getZ(), SPARKS, 2.0D);
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 2.0D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, getX(), getY(), getZ(), HbmSoundEvents.WEAPON_MUKE_EXPLOSION, SoundSource.HOSTILE, VOLUME, 0.9F);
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
