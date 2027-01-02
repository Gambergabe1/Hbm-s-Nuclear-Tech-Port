package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.world.Meteorite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A rock from space on its way down. */
public final class MeteorEntity extends Entity {
    private static final double HEIGHT = 384.0D;
    private static final double TERMINAL_VELOCITY = -2.5D;
    private static final double SPREAD = 100.0D;
    private static final float POWER = 5.0F;
    private static final int TAIL = 75;
    private static final int KEEP_LOADED_INTERVAL = 10;

    /** Whether it leaves the landscape alone, except for the place it ends up at. */
    private boolean safe;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** @param diverted whether it comes in at an angle and does not do much damage */
    public static void spawnNear(ServerLevel level, Vec3 pos, boolean diverted) {
        MeteorEntity meteor = new MeteorEntity(HbmEntityTypes.METEOR.get(), level);
        double speed = diverted ? 3.0D : 1.0D;
        meteor.setPos(pos.x + (level.random.nextDouble() * 2.0D - 1.0D) * SPREAD, HEIGHT, pos.z + (level.random.nextDouble() * 2.0D - 1.0D) * SPREAD);
        meteor.setDeltaMovement((level.random.nextDouble() - 0.5D) * speed, TERMINAL_VELOCITY, (level.random.nextDouble() - 0.5D) * speed);
        meteor.safe = diverted;
        level.addFreshEntity(meteor);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            for (int i = 0; i < 5; i++) {
                Vec3 spark = position().add(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
                level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, spark.x, spark.y, spark.z, 0.0D, 0.0D, 0.0D);
                level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, spark.x, spark.y, spark.z, 0.0D, 0.05D, 0.0D);
            }
            return;
        }
        if (getY() < level.getMinBuildHeight()) {
            discard();
            return;
        }
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
            MissileEntity.keepLoaded(level, position().add(getDeltaMovement().scale(KEEP_LOADED_INTERVAL)));
        }
        Vec3 to = position().add(getDeltaMovement());
        HitResult hit = level.clip(new ClipContext(position(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() == HitResult.Type.MISS) {
            setPos(to);
        } else {
            setPos(hit.getLocation());
            discard();
            impact(level);
        }
    }

    private void impact(ServerLevel level) {
        level.explode(this, getX(), getY(), getZ(), POWER + random.nextFloat(), safe ? Level.ExplosionInteraction.NONE : Level.ExplosionInteraction.TNT);
        ExplosionLarge.spawnParticles(level, getX(), getY() + 5.0D, getZ(), TAIL);
        ExplosionLarge.spawnParticles(level, getX() + 5.0D, getY(), getZ(), TAIL);
        ExplosionLarge.spawnParticles(level, getX() - 5.0D, getY(), getZ(), TAIL);
        ExplosionLarge.spawnParticles(level, getX(), getY(), getZ() + 5.0D, TAIL);
        ExplosionLarge.spawnParticles(level, getX(), getY(), getZ() - 5.0D, TAIL);
        Meteorite.land(level, BlockPos.containing(position()));
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 100.0F, 0.5F + random.nextFloat() * 0.1F);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        safe = tag.getBoolean("safe");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("safe", safe);
    }
}
