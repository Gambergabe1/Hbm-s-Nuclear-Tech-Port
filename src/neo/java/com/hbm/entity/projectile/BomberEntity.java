package com.hbm.entity.projectile;

import com.hbm.airstrike.Airstrike;
import com.hbm.client.sound.EntityLoopSound;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Flies over the place that an airstrike was called to, unless somebody shoots it down. */
public final class BomberEntity extends Entity {
    /** How far from its target it appears; it covers a block each tick. */
    public static final int DISTANCE = 100;
    private static final int ALTITUDE = 50;
    private static final int HEALTH = 50;
    private static final int KEEP_LOADED_INTERVAL = 10;
    private static final double FALL = 0.025D;
    private static final float CRASH_POWER = 25.0F;
    private static final EntityDataAccessor<String> AIRSTRIKE = SynchedEntityData.defineId(BomberEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> PLANE = SynchedEntityData.defineId(BomberEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> REMAINING_HEALTH = SynchedEntityData.defineId(BomberEntity.class, EntityDataSerializers.FLOAT);

    private int age;

    public BomberEntity(EntityType<? extends BomberEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void call(ServerLevel level, Holder<Airstrike> airstrike, Vec3 target) {
        BomberEntity bomber = new BomberEntity(HbmEntityTypes.BOMBER.get(), level);
        float angle = level.random.nextFloat() * Mth.TWO_PI;
        Vec3 course = new Vec3(Mth.cos(angle), 0.0D, Mth.sin(angle));
        bomber.setPos(target.subtract(course.scale(DISTANCE)).add(0.0D, ALTITUDE, 0.0D));
        bomber.setDeltaMovement(course);
        bomber.entityData.set(AIRSTRIKE, airstrike.unwrapKey().orElseThrow().location().toString());
        WeightedRandom.getRandomItem(level.random, airstrike.value().planes())
            .ifPresent(plane -> bomber.entityData.set(PLANE, airstrike.value().planes().indexOf(plane)));
        bomber.turn(course);
        bomber.yRotO = bomber.getYRot();
        MissileEntity.keepLoaded(level, bomber.position());
        level.addFreshEntity(bomber);
    }

    @Nullable
    private Airstrike airstrike() {
        ResourceLocation id = ResourceLocation.tryParse(entityData.get(AIRSTRIKE));
        return id == null ? null : registryAccess().registryOrThrow(Airstrike.REGISTRY).get(id);
    }

    @Nullable
    public Airstrike.Plane plane() {
        Airstrike airstrike = airstrike();
        int plane = entityData.get(PLANE);
        return airstrike == null || plane >= airstrike.planes().size() ? null : airstrike.planes().get(plane);
    }

    private boolean isShotDown() {
        return entityData.get(REMAINING_HEALTH) <= 0.0F;
    }

    private void turn(Vec3 motion) {
        setXRot((float) Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
        setYRot((float) Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(AIRSTRIKE, "").define(PLANE, 0).define(REMAINING_HEALTH, (float) HEALTH);
    }

    @Override
    public void tick() {
        baseTick();
        age++;
        if (!(level() instanceof ServerLevel level)) {
            Airstrike.Plane plane = plane();
            if (age == 1 && plane != null) {
                EntityLoopSound.play(this, plane.sound().value());
            }
            return;
        }
        Airstrike airstrike = airstrike();
        if (airstrike == null || age > airstrike.timing().duration() && !isShotDown() || getY() < level.getMinBuildHeight()) {
            discard();
            return;
        }
        if (age % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
            MissileEntity.keepLoaded(level, position().add(getDeltaMovement().scale(KEEP_LOADED_INTERVAL)));
        }
        setPos(position().add(getDeltaMovement()));
        turn(getDeltaMovement());
        if (isShotDown()) {
            goDown(level);
            return;
        }
        Airstrike.Timing timing = airstrike.timing();
        if (age > timing.start() && age < timing.stop() && age % timing.interval() == 0) {
            release(level, airstrike.payload());
        }
    }

    private void goDown(ServerLevel level) {
        setDeltaMovement(getDeltaMovement().add(0.0D, -FALL, 0.0D));
        level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 10, 0.5D, 0.5D, 0.5D, 0.05D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 10, 0.5D, 0.5D, 0.5D, 0.05D);
        if (!level.getBlockState(blockPosition()).getCollisionShape(level, blockPosition()).isEmpty()) {
            discard();
            ExplosionLarge.explodeFire(level, getX(), getY(), getZ(), CRASH_POWER, true, false, true);
            play(HbmSoundEvents.ENTITY_PLANE_CRASH, 10.0F, 1.0F);
        }
    }

    private void release(ServerLevel level, Airstrike.Payload payload) {
        payload.sound().ifPresent(sound -> play(sound.value(), 10.0F, 0.9F + random.nextFloat() * 0.2F));
        Vec3 below = position().add(random.nextDouble() - 0.5D, -random.nextDouble(), random.nextDouble() - 0.5D);
        payload.bomblet().ifPresent(bomblet -> BombletEntity.release(
            level, below,
            getDeltaMovement().add(random.nextGaussian() * payload.scatter(), 0.0D, random.nextGaussian() * payload.scatter()),
            bomblet, new Vec3(0.0D, -bomblet.gravity(), 0.0D)));
        payload.ammo().ifPresent(ammo -> BulletImpact.fire(level, this, ammo.value(), below, new Vec3(0.0D, -1.0D, 0.0D), 1.0F, 0.1F));
        payload.structure().ifPresent(structure -> FallingStructureEntity.release(level, structure, below));
        payload.gas().ifPresent(gas -> BulletImpact.release(
            level, null, gas, payload.gasOnGround() ? Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPosition())) : below));
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, blockPosition(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    @Override
    public boolean isPickable() {
        return !isShotDown();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isShotDown()) {
            return false;
        }
        entityData.set(REMAINING_HEALTH, entityData.get(REMAINING_HEALTH) - amount);
        if (isShotDown()) {
            ExplosionLarge.explode(level(), getX(), getY(), getZ(), 5.0F, true, false, true);
            play(HbmSoundEvents.ENTITY_PLANE_SHOT_DOWN, 25.0F, 1.0F);
        }
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        age = tag.getInt("age");
        entityData.set(AIRSTRIKE, tag.getString("airstrike"));
        entityData.set(PLANE, tag.getInt("plane"));
        entityData.set(REMAINING_HEALTH, tag.getFloat("health"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("age", age);
        tag.putString("airstrike", entityData.get(AIRSTRIKE));
        tag.putInt("plane", entityData.get(PLANE));
        tag.putFloat("health", entityData.get(REMAINING_HEALTH));
    }
}
