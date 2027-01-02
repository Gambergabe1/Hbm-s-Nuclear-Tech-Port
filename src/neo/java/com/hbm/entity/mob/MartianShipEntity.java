package com.hbm.entity.mob;

import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

/** Circles over its target, shoots lasers and rockets and burns whatever it flies over. */
public class MartianShipEntity extends BossMob {
    private static final EntityDataAccessor<Boolean> BEAM = SynchedEntityData.defineId(MartianShipEntity.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceKey<Ammunition> LASER = Ammunition.projectile("laser");
    private static final ResourceKey<Ammunition> ROCKET = Ammunition.projectile("martian_rocket");
    private static final double RANGE = 100.0D;
    private static final double VIEW_DISTANCE = 700.0D;
    private static final int SCAN_INTERVAL = 50;
    private static final int HURT_COOLDOWN = 5;
    /** In ticks; it takes longer than others to come down. */
    private static final int FALL = 30;
    private static final double OVERSHOOT = 35.0D;
    private static final int BEAM_DURATION = 30;
    private static final double BEAM_RADIUS = 5.0D;
    private static final float BEAM_DAMAGE = 1000.0F;
    private static final int ATTACK_CYCLE = 300;
    private static final int LASER_TICKS = 200;
    private static final int EXPLOSION_RADIUS = 25;

    private int scanCooldown;
    private int courseCooldown;
    private int hurtCooldown;
    private int beamTicks;
    private Vec3 waypoint = Vec3.ZERO;
    private final List<LivingEntity> others = new ArrayList<>();

    public MartianShipEntity(EntityType<? extends MartianShipEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
        xpReward = 500;
        deathTime = -FALL;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.FOLLOW_RANGE, RANGE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAM, false);
    }

    /** Leaves everybody alone for a while. */
    public void delay(int ticks) {
        scanCooldown = ticks;
    }

    public boolean hasBeam() {
        return entityData.get(BEAM);
    }

    /** How far down it is to the ground. */
    public double beamLength(Vec3 from) {
        Vec3 bottom = new Vec3(from.x, level().getMinBuildHeight(), from.z);
        return from.y - level().clip(new ClipContext(from, bottom, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this)).getLocation().y;
    }

    @Override
    protected float resilience() {
        return 20.0F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (hurtCooldown > 0 || !super.hurt(source, amount)) {
            return false;
        }
        hurtCooldown = HURT_COOLDOWN;
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        hurtCooldown--;
        if (getTarget() != null && !isPrey(getTarget())) {
            setTarget(null);
        }
        if (--scanCooldown <= 0) {
            scan(level);
            scanCooldown = SCAN_INTERVAL;
        }
        LivingEntity target = getTarget();
        fly(level, target);
        if (target != null && Math.abs(target.getX() - getX()) + Math.abs(target.getZ() - getZ()) < 25.0D) {
            beamTicks = BEAM_DURATION;
        }
        if (beamTicks > 0) {
            beamTicks--;
            if (!hasBeam()) {
                playSound(HbmSoundEvents.ENTITY_UFO_BEAM, getSoundVolume(), 1.0F);
            }
            entityData.set(BEAM, true);
            beam(level);
        } else {
            entityData.set(BEAM, false);
        }
        boolean lasers = tickCount % ATTACK_CYCLE < LASER_TICKS;
        int interval = lasers ? 2 : 10;
        if (tickCount % interval == 0) {
            others.removeIf(entity -> !isPrey(entity));
            // Every second shot is for whoever else is around.
            LivingEntity victim = tickCount % (2 * interval) == 0 && !others.isEmpty() ? others.get(random.nextInt(others.size())) : target;
            if (victim != null && lasers) {
                shootLaser(level, victim);
            } else if (victim != null) {
                launchRocket(level, victim);
            }
        }
    }

    private boolean isPrey(LivingEntity entity) {
        return entity != this && entity.isAlive() && entity.canBeSeenAsEnemy() && !(entity instanceof MartianShipEntity) && !(entity instanceof ArmorStand)
            && !(entity instanceof Player && entity.isInvisible()) && entity.level() == level();
    }

    private void scan(ServerLevel level) {
        others.clear();
        Player closest = null;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RANGE, RANGE * 0.5D, RANGE), this::isPrey)) {
            if (entity instanceof Player player && (closest == null || distanceToSqr(player) < distanceToSqr(closest))) {
                closest = player;
            }
            if (distanceToSqr(entity) < RANGE * RANGE && hasLineOfSight(entity)) {
                others.add(entity);
            }
        }
        others.remove(closest);
        setTarget(closest != null ? closest : others.isEmpty() ? null : others.get(random.nextInt(others.size())));
    }

    private void fly(ServerLevel level, @Nullable LivingEntity target) {
        if (horizontalCollision || verticalCollision) {
            courseCooldown = 0;
        }
        if (--courseCooldown <= 0 && target != null) {
            Vec3 path = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (path.lengthSqr() < 1.0E-4D || random.nextInt(3) > 0) {
                path = new Vec3(1.0D, 0.0D, 0.0D).yRot(random.nextFloat() * Mth.TWO_PI);
            }
            Vec3 goal = target.position().add(path.normalize().scale(OVERSHOOT));
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(goal.x), Mth.floor(goal.z));
            waypoint = new Vec3(goal.x, Math.max(ground + 20 + random.nextInt(15), target.getY() + 15.0D), goal.z);
            courseCooldown = 40 + random.nextInt(20);
        }
        Vec3 path = waypoint.subtract(position());
        boolean flies = courseCooldown > 0 && path.lengthSqr() > 25.0D;
        setDeltaMovement(flies ? path.normalize().scale(target instanceof Player ? 5.0D : 2.0D) : Vec3.ZERO);
    }

    private void beam(ServerLevel level) {
        double ground = getY() - beamLength(position());
        DamageSource source = level.damageSources().source(HbmDamageTypes.COMBINE, this);
        AABB column = new AABB(getX() - BEAM_RADIUS, ground, getZ() - BEAM_RADIUS, getX() + BEAM_RADIUS, getY(), getZ() + BEAM_RADIUS);
        for (Entity entity : level.getEntities(this, column, entity -> !(entity instanceof MartianShipEntity) && !(entity instanceof BulletEntity))) {
            entity.hurt(source, BEAM_DAMAGE);
            entity.igniteForSeconds(5.0F);
            if (entity instanceof LivingEntity living) {
                HbmEffectUtil.applyRadiation(living, 5.0F);
            }
        }
        for (ServerPlayer player : level.players()) {
            level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true, getX(), ground + 0.5D, getZ(), 20, 1.0D, 0.2D, 1.0D, 0.1D);
            level.sendParticles(player, ParticleTypes.LARGE_SMOKE, true, getX(), ground + 0.5D, getZ(), 5, 1.0D, 0.2D, 1.0D, 0.1D);
        }
    }

    private void shootLaser(ServerLevel level, LivingEntity victim) {
        // From somewhere along the edge that faces the victim.
        Vec3 edge = victim.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize().yRot((random.nextInt(160) - 80) * Mth.DEG_TO_RAD);
        Vec3 from = position().add(edge.scale(10.0D)).add(0.0D, 0.5D, 0.0D);
        BulletImpact.fire(level, this, LASER, from, victim.getBoundingBox().getCenter().subtract(from), 2.0F, 0.02F);
        playSound(HbmSoundEvents.WEAPON_BALLS_LASER, 5.0F, 1.0F);
    }

    private void launchRocket(ServerLevel level, LivingEntity victim) {
        Vec3 from = position().subtract(0.0D, 0.5D, 0.0D);
        BulletImpact.fire(level, this, ROCKET, from, victim.getBoundingBox().getCenter().subtract(from), 2.0F, 0.02F);
        playSound(HbmSoundEvents.TURRET_RICHARD_FIRE, 5.0F, 1.0F);
    }

    @Override
    protected void tickDeath() {
        setDeltaMovement(getDeltaMovement().add(0.0D, -0.05D, 0.0D));
        if (level() instanceof ServerLevel level) {
            entityData.set(BEAM, false);
            if (deathTime == -10) {
                playSound(HbmSoundEvents.ENTITY_CHOPPER_DAMAGE, getSoundVolume(), 1.0F);
            } else if (deathTime == 19) {
                NuclearExplosionEntity.detonate(level, getBoundingBox().getCenter(), EXPLOSION_RADIUS, false);
                reward(level, "bossufo", HbmItems.COIN_UFO.get(), REWARD_RANGE);
            }
        }
        super.tickDeath();
    }

    /** In ticks, or 0 if it still flies. */
    public int fallTime() {
        return isDeadOrDying() ? deathTime + FALL : 0;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }
}
