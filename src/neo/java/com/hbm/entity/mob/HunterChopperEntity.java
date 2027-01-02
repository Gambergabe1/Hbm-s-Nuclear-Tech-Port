package com.hbm.entity.mob;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.projectile.ChopperMineEntity;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;

/** Shoots at whatever is closest and drops mines on it; only explosions and the like get through its armor. */
public class HunterChopperEntity extends BossMob {
    private static final TagKey<DamageType> VULNERABLE_TO = TagKey.create(
        Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "hurts_hunter_chopper"));
    private static final EntityDataAccessor<Boolean> CRASHING = SynchedEntityData.defineId(HunterChopperEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double SIGHT = 250.0D;
    private static final double ATTACK_RANGE = 64.0D;
    private static final double VIEW_DISTANCE = 158.0D;
    private static final int SEARCH_INTERVAL = 10;
    private static final float STRAY = 16.0F;
    private static final double MAX_WAYPOINT_DISTANCE = 60.0D;
    private static final float TURN_SPEED = 10.0F;
    private static final float MAX_PITCH = 30.0F;
    private static final int ATTACK_CYCLE = 200;
    private static final int CHARGE_AT = 80;
    private static final int SHOOT_FROM = 120;
    private static final ResourceKey<Ammunition> BULLET = Ammunition.projectile("chopper_bullet");
    private static final float BULLET_SPEED = 3.0F;
    private static final int MINE_COOLDOWN = 100;
    private static final double MINE_SPEED = 0.3D;
    private static final double MAX_CRASH_SPEED = 1.5D;

    private Vec3 waypoint = Vec3.ZERO;
    private int courseCooldown;
    private int attackTicks;
    private int mineTicks;
    @Nullable
    private DamageSource lastBlow;

    public HunterChopperEntity(EntityType<? extends HunterChopperEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        xpReward = 500;
        ServerBossEvent bar = bar();
        if (bar != null) {
            bar.setDarkenScreen(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.FOLLOW_RANGE, SIGHT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CRASHING, false);
    }

    public boolean isCrashing() {
        return entityData.get(CRASHING);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (!(level() instanceof ServerLevel level) || isInvulnerableTo(source) || !source.is(VULNERABLE_TO) || isCrashing() || isDeadOrDying()) {
            return false;
        }
        if (amount >= getHealth()) {
            lastBlow = source;
            entityData.set(CRASHING, true);
            setHealth(0.1F);
            explode(10.0F);
            playSound(HbmSoundEvents.ENTITY_CHOPPER_DAMAGE, getSoundVolume(), 1.0F);
            return true;
        }
        if (!super.hurt(source, amount)) {
            return false;
        }
        level.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 24, 0.0D, 0.0D, 0.0D, 0.75D);
        if (random.nextInt(15) == 0) {
            explode(5.0F);
            spawnAtLocation(random.nextInt(10) < 6 ? HbmItems.COMBINE_SCRAP.get() : HbmItems.PLATE_COMBINE_STEEL.get());
        }
        return true;
    }

    private void explode(float radius) {
        level().explode(this, getX(), getY(), getZ(), radius, EventHooks.canEntityGrief(level(), this), Level.ExplosionInteraction.MOB);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (isCrashing()) {
            crash(level);
            return;
        }
        LivingEntity target = getTarget();
        if (target != null && !canHunt(target)) {
            target = null;
        }
        if ((target == null || attackTicks <= 0) && tickCount % SEARCH_INTERVAL == 0) {
            target = findTarget(level);
        }
        setTarget(target);
        fly(level, target);
        if (target != null && target.distanceToSqr(this) < ATTACK_RANGE * ATTACK_RANGE) {
            attack(level, target);
        } else {
            attackTicks = 0;
        }
        turn(target);
    }

    private boolean canHunt(LivingEntity entity) {
        return entity != this && entity.isAlive() && entity.canBeSeenAsEnemy() && !(entity instanceof HunterChopperEntity) && !(entity instanceof ArmorStand)
            && entity.distanceToSqr(this) < SIGHT * SIGHT;
    }

    @Nullable
    private LivingEntity findTarget(ServerLevel level) {
        LivingEntity closest = null;
        double distance = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SIGHT), this::canHunt)) {
            // Whoever sneaks only gets noticed from closer by.
            double noticed = entity.distanceToSqr(this) * (entity.isCrouching() ? 1.5625D : 1.0D);
            if (noticed < Math.min(distance, SIGHT * SIGHT)) {
                closest = entity;
                distance = noticed;
            }
        }
        return closest;
    }

    private void fly(ServerLevel level, @Nullable LivingEntity target) {
        double distance = waypoint.distanceTo(position());
        if (distance < 1.0D || distance > MAX_WAYPOINT_DISTANCE) {
            chooseWaypoint(level, target == null ? position() : target.position());
        }
        if (courseCooldown-- > 0) {
            return;
        }
        courseCooldown += random.nextInt(5) + 2;
        if (horizontalCollision || verticalCollision) {
            chooseWaypoint(level, position());
        }
        Vec3 path = waypoint.subtract(position());
        setDeltaMovement(getDeltaMovement().add(path.normalize().scale(0.1D)));
    }

    private void chooseWaypoint(ServerLevel level, Vec3 around) {
        double x = around.x + (random.nextFloat() * 2.0F - 1.0F) * STRAY;
        double z = around.z + (random.nextFloat() * 2.0F - 1.0F) * STRAY;
        waypoint = new Vec3(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) + 10 + random.nextInt(15), z);
    }

    private void attack(ServerLevel level, LivingEntity target) {
        attackTicks = (attackTicks + 1) % ATTACK_CYCLE;
        if (attackTicks == CHARGE_AT) {
            playSound(HbmSoundEvents.ENTITY_CHOPPER_CHARGE, 5.0F, 1.0F);
        }
        if (attackTicks >= SHOOT_FROM && attackTicks % 2 == 0) {
            playSound(HbmSoundEvents.WEAPON_OSIPR_SHOOT, getSoundVolume(), 1.0F);
            Vec3 look = getLookAngle();
            Vec3 from = position().add(look.x * 2.0D, -0.5D, look.z * 2.0D);
            Vec3 stray = new Vec3(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            BulletImpact.fire(level, this, BULLET, from, target.getBoundingBox().getCenter().add(stray).subtract(from), BULLET_SPEED, 0.0F);
        }
        if (++mineTicks > MINE_COOLDOWN && random.nextInt(15) == 0) {
            mineTicks = 0;
            playSound(HbmSoundEvents.ENTITY_CHOPPER_DROP, 15.0F, 1.0F);
            dropMine(level, 0.0D, 0.0D);
            if (random.nextInt(3) == 0) {
                dropMine(level, 1.0D, 0.0D);
                dropMine(level, -1.0D, 0.0D);
                dropMine(level, 0.0D, 1.0D);
                dropMine(level, 0.0D, -1.0D);
            }
        }
    }

    private void dropMine(ServerLevel level, double x, double z) {
        level.addFreshEntity(new ChopperMineEntity(level, getX(), getY() - 0.5D, getZ(), x, -MINE_SPEED, z, this));
    }

    private void turn(@Nullable LivingEntity target) {
        Vec3 motion = getDeltaMovement();
        Vec3 path = target == null ? motion : target.position().subtract(position());
        if (path.horizontalDistanceSqr() > 1.0E-4D) {
            setYRot(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-path.x, path.z)), TURN_SPEED));
        }
        setXRot(Mth.clamp((float) -Math.toDegrees(Math.atan2(motion.y, motion.horizontalDistance())), -MAX_PITCH, MAX_PITCH));
    }

    private void crash(ServerLevel level) {
        Vec3 motion = getDeltaMovement();
        double boost = motion.horizontalDistance() < MAX_CRASH_SPEED ? 1.2D : 1.0D;
        setDeltaMovement(motion.x * boost, motion.y - 0.08D, motion.z * boost);
        setYRot(getYRot() + 20.0F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 5, 1.0D, 0.5D, 1.0D, 0.02D);
        if (random.nextInt(20) == 0) {
            explode(5.0F);
        }
        if (onGround() || isInWater()) {
            explode(15.0F);
            setHealth(0.0F);
            die(lastBlow == null ? damageSources().generic() : lastBlow);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("crashing", isCrashing());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CRASHING, tag.getBoolean("crashing"));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }
}
