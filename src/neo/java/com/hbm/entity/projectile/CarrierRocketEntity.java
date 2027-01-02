package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.satellite.Satellites;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Takes a single satellite from a launch pad into its orbit. It drops its boosters on the way. */
public final class CarrierRocketEntity extends Entity {
    private static final EntityDataAccessor<Boolean> BOOSTERS = SynchedEntityData.defineId(CarrierRocketEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double ORBIT = 600.0D;
    private static final double BOOSTER_SEPARATION = 300.0D;
    private static final double BOOSTER_DISTANCE = 1.5D;
    private static final double BOOSTER_NOZZLE_DISTANCE = 2.5D;
    private static final double ACCELERATION = 0.0005D;
    private static final double MAX_SPEED = 3.0D;
    private static final int SHOCK_TIME = 20;
    private static final int KEEP_LOADED_INTERVAL = 10;

    private ItemStack payload = ItemStack.EMPTY;
    private double acceleration;

    public CarrierRocketEntity(EntityType<? extends CarrierRocketEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void launch(ServerLevel level, Vec3 pos, ItemStack payload) {
        CarrierRocketEntity rocket = new CarrierRocketEntity(HbmEntityTypes.CARRIER_ROCKET.get(), level);
        rocket.setPos(pos);
        rocket.payload = payload;
        level.addFreshEntity(rocket);
    }

    public boolean hasBoosters() {
        return entityData.get(BOOSTERS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BOOSTERS, true);
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            exhaust(5, 0.0D, 0.0D, 0.75D);
            if (hasBoosters()) {
                exhaust(1, BOOSTER_NOZZLE_DISTANCE, 0.0D, 0.15D);
                exhaust(1, -BOOSTER_NOZZLE_DISTANCE, 0.0D, 0.15D);
                exhaust(1, 0.0D, BOOSTER_NOZZLE_DISTANCE, 0.15D);
                exhaust(1, 0.0D, -BOOSTER_NOZZLE_DISTANCE, 0.15D);
            }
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
        if (tickCount < SHOCK_TIME) {
            ExplosionLarge.spawnShock(level, getX(), getY(), getZ(), 13 + random.nextInt(3), 4.0D + random.nextGaussian() * 2.0D);
        }
        if (getY() > BOOSTER_SEPARATION && hasBoosters()) {
            entityData.set(BOOSTERS, false);
            dropBooster(level, 1, 0);
            dropBooster(level, -1, 0);
            dropBooster(level, 0, 1);
            dropBooster(level, 0, -1);
        }
        if (getY() > ORBIT) {
            Satellites.launch(level, payload, position());
            discard();
        }
    }

    private void exhaust(int count, double x, double z, double spread) {
        for (int i = 0; i < count; i++) {
            level().addAlwaysVisibleParticle(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, true,
                getX() + x + random.nextGaussian() * spread, getY() - 0.25D, getZ() + z + random.nextGaussian() * spread, 0.0D, -0.2D, 0.0D);
        }
    }

    private void dropBooster(ServerLevel level, int x, int z) {
        double outwards = 0.45D + random.nextDouble() * 0.2D;
        double sideways = random.nextGaussian() * 0.1D;
        RocketBoosterEntity.drop(level, position().add(x * BOOSTER_DISTANCE, 0.0D, z * BOOSTER_DISTANCE),
            new Vec3(x == 0 ? sideways : x * outwards, getDeltaMovement().y, z == 0 ? sideways : z * outwards));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 700.0D * 700.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        payload = ItemStack.parseOptional(registryAccess(), tag.getCompound("payload"));
        acceleration = tag.getDouble("acceleration");
        entityData.set(BOOSTERS, tag.getBoolean("boosters"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("payload", payload.saveOptional(registryAccess()));
        tag.putDouble("acceleration", acceleration);
        tag.putBoolean("boosters", hasBoosters());
    }
}
