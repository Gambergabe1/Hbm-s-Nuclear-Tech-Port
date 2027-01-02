package com.hbm.entity.projectile;

import com.hbm.missile.Missile;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** What a cluster missile lets go of. */
public class BombletEntity extends Entity {
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(BombletEntity.class, EntityDataSerializers.FLOAT);
    private static final int LIFETIME = 6000;
    private static final int KEEP_LOADED_INTERVAL = 10;
    /** Fast enough to spread smaller ones. */
    private static final double SHEDDING_MOTION = -0.75D;
    private static final int SHEDDING_CHANCE = 10;

    @Nullable
    private Missile.Bomblet bomblet;
    private Vec3 acceleration = Vec3.ZERO;

    public BombletEntity(EntityType<? extends BombletEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void release(ServerLevel level, Vec3 from, Vec3 motion, Missile.Bomblet bomblet, Vec3 acceleration) {
        BombletEntity entity = new BombletEntity(HbmEntityTypes.BOMBLET.get(), level);
        entity.setPos(from);
        entity.setDeltaMovement(motion);
        entity.bomblet = bomblet;
        entity.acceleration = acceleration;
        entity.entityData.set(SCALE, bomblet.scale());
        entity.turn(motion);
        entity.xRotO = entity.getXRot();
        entity.yRotO = entity.getYRot();
        level.addFreshEntity(entity);
    }

    public float scale() {
        return entityData.get(SCALE);
    }

    private void turn(Vec3 motion) {
        setXRot((float) Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
        setYRot((float) Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SCALE, 1.0F);
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            level().addAlwaysVisibleParticle(ParticleTypes.SMOKE, true, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            return;
        }
        if (bomblet == null || tickCount > LIFETIME || getY() < level.getMinBuildHeight()) {
            discard();
            return;
        }
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
            MissileEntity.keepLoaded(level, position().add(getDeltaMovement().scale(KEEP_LOADED_INTERVAL)));
        }
        Vec3 from = position();
        Vec3 motion = getDeltaMovement();
        Vec3 to = from.add(motion);
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        if (hit.getType() != HitResult.Type.MISS) {
            setPos(hit.getLocation());
            discard();
            bomblet.warhead().goOff(level, this, position(), motion);
            return;
        }
        setPos(to);
        turn(motion);
        setDeltaMovement(motion.add(acceleration));
        if (motion.y < SHEDDING_MOTION && random.nextInt(SHEDDING_CHANCE) == 0) {
            bomblet.sheds().ifPresent(smaller -> release(
                level, position(), new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()), smaller, acceleration));
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0D * 256.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        bomblet = Missile.Bomblet.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, registryAccess()), tag.get("bomblet")).result().orElse(null);
        acceleration = new Vec3(tag.getDouble("accelerationX"), tag.getDouble("accelerationY"), tag.getDouble("accelerationZ"));
        if (bomblet != null) {
            entityData.set(SCALE, bomblet.scale());
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (bomblet != null) {
            Missile.Bomblet.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registryAccess()), bomblet).ifSuccess(saved -> tag.put("bomblet", saved));
        }
        tag.putDouble("accelerationX", acceleration.x);
        tag.putDouble("accelerationY", acceleration.y);
        tag.putDouble("accelerationZ", acceleration.z);
    }
}
