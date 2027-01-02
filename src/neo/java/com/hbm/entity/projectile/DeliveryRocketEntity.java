package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Brings what somebody ordered. */
public final class DeliveryRocketEntity extends Entity {
    private static final double HEIGHT = 300.0D;
    private static final double SPREAD = 10.0D;
    private static final Vec3 VELOCITY = new Vec3(0.0D, -2.0D, 0.0D);
    private static final int KEEP_LOADED_INTERVAL = 10;

    private ItemStack payload = ItemStack.EMPTY;

    public DeliveryRocketEntity(EntityType<? extends DeliveryRocketEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void sendTo(Player customer, ItemStack payload) {
        Level level = customer.level();
        DeliveryRocketEntity rocket = new DeliveryRocketEntity(HbmEntityTypes.DELIVERY_ROCKET.get(), level);
        rocket.setPos(start(customer, level));
        rocket.setDeltaMovement(VELOCITY);
        rocket.payload = payload;
        level.addFreshEntity(rocket);
    }

    private static Vec3 start(Player customer, Level level) {
        Vec3 eyes = customer.getEyePosition();
        if (level.dimensionType().hasCeiling()) {
            Vec3 up = new Vec3(eyes.x, level.getMaxBuildHeight(), eyes.z);
            return level.clip(new ClipContext(eyes, up, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, customer)).getLocation().subtract(0.0D, 0.5D, 0.0D);
        }
        double x = eyes.x + level.random.nextGaussian() * SPREAD;
        double z = eyes.z + level.random.nextGaussian() * SPREAD;
        double y = Math.max(HEIGHT, level.getMaxBuildHeight());
        boolean ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) > level.getMinBuildHeight();
        return ground ? new Vec3(x, y, z) : new Vec3(eyes.x, y, eyes.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            for (int i = 0; i < 3; i++) {
                level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, getX(), getY() - i * 0.5D, getZ(), 0.0D, -0.1D, 0.0D);
                level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, getX(), getY() + i * 0.5D, getZ(), 0.0D, 0.05D, 0.0D);
            }
            return;
        }
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
        }
        HitResult hit = level.clip(new ClipContext(position(), position().add(VELOCITY), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        setPos(hit.getLocation());
        if (hit.getType() != HitResult.Type.MISS || getY() < level.getMinBuildHeight()) {
            discard();
            deliver(level);
        }
    }

    private void deliver(ServerLevel level) {
        ExplosionLarge.spawnParticles(level, getX(), getY(), getZ(), 50);
        level.playSound(null, blockPosition(), HbmSoundEvents.ENTITY_OLD_EXPLOSION, SoundSource.NEUTRAL, 10.0F, 0.5F + random.nextFloat() * 0.1F);
        if (!payload.isEmpty()) {
            level.addFreshEntity(new ItemEntity(level, getX(), getY() + 1.0D, getZ(), payload, 0.0D, 0.0D, 0.0D));
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        payload = ItemStack.parseOptional(registryAccess(), tag.getCompound("payload"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("payload", payload.saveOptional(registryAccess()));
    }
}
