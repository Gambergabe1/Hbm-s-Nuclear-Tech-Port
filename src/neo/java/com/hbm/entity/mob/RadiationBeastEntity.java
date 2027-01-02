package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** A blaze that has had too much radiation, or what comes out of a reactor after it has melted down. */
public class RadiationBeastEntity extends Monster implements Boss, IRadiationImmune {
    private static final EntityDataAccessor<Integer> VICTIM = SynchedEntityData.defineId(RadiationBeastEntity.class, EntityDataSerializers.INT);
    private static final double HEALTH = 120.0D;
    private static final double LEADER_HEALTH = 360.0D;
    private static final double REWARD_RANGE = 50.0D;
    private static final double AURA_RANGE = 32.0D;
    private static final float AURA = 500.0F;
    private static final int ATTACK_INTERVAL = 20;
    private static final double TOUCH_DISTANCE_SQR = 4.0D;
    private static final double BEAM_DISTANCE_SQR = 30.0D;
    private static final float BEAM_DAMAGE = 16.0F;
    private static final float BEAM_FALLOUT = 150.0F;
    private static final float BEAM_FALLOUT_LIMIT = 1000.0F;
    private static final SoundEvent[] CLICKS = {
        HbmSoundEvents.ITEM_GEIGER1, HbmSoundEvents.ITEM_GEIGER2, HbmSoundEvents.ITEM_GEIGER3, HbmSoundEvents.ITEM_GEIGER4, HbmSoundEvents.ITEM_GEIGER5,
        HbmSoundEvents.ITEM_GEIGER6
    };

    private float hoverHeight = 0.5F;
    private int hoverTicks;
    private int attackCooldown;

    public RadiationBeastEntity(EntityType<? extends RadiationBeastEntity> type, Level level) {
        super(type, level);
        xpReward = 30;
        noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, HEALTH)
            .add(Attributes.ATTACK_DAMAGE, 16.0D)
            .add(Attributes.ARMOR, 8.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VICTIM, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(4, new AttackGoal());
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0D));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D, 0.0F));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, RadiationBeastEntity.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Not even the leader has one. */
    @Nullable
    @Override
    public ServerBossEvent bar() {
        return null;
    }

    /** Makes it one that is worth a coin. */
    public void lead() {
        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(LEADER_HEALTH);
        }
        setHealth(getMaxHealth());
    }

    public boolean isLeader() {
        return getMaxHealth() > HEALTH + 30.0D;
    }

    /** Whom its beam is on. */
    @Nullable
    public Entity victim() {
        int id = entityData.get(VICTIM);
        return id == 0 ? null : level().getEntity(id);
    }

    @Override
    public void aiStep() {
        if (!onGround() && getDeltaMovement().y < 0.0D) {
            setDeltaMovement(getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
        }
        if (level() instanceof ServerLevel level) {
            if (isAlive()) {
                HbmEffectUtil.radiate(level, position(), AURA_RANGE, AURA, 0.0F);
            }
        } else if (isLeader()) {
            spark(ParticleTypes.LAVA, 1.0D);
        } else {
            for (int i = 0; i < 6; i++) {
                spark(ParticleTypes.MYCELIUM, 1.5D);
            }
            if (random.nextInt(6) == 0) {
                spark(ParticleTypes.FLAME, 1.0D);
            }
        }
        super.aiStep();
    }

    private void spark(ParticleOptions particle, double width) {
        level().addParticle(particle, getRandomX(0.5D * width), getRandomY(), getRandomZ(0.5D * width), 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isInWaterRainOrBubble()) {
            hurt(damageSources().drown(), 1.0F);
        }
        attackCooldown = Math.max(0, attackCooldown - 1);
        if (--hoverTicks <= 0) {
            hoverTicks = 100;
            hoverHeight = (float) random.triangle(0.5D, 6.891D);
        }
        LivingEntity target = getTarget();
        if (target != null && target.getEyeY() > getEyeY() + hoverHeight && canAttack(target)) {
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.add(0.0D, (0.3D - motion.y) * 0.3D, 0.0D));
            hasImpulse = true;
        }
        entityData.set(VICTIM, target != null && attackCooldown < ATTACK_INTERVAL / 2 && getSensing().hasLineOfSight(target) ? target.getId() : 0);
    }

    private void attack(ServerLevel level, LivingEntity target) {
        double distance = distanceToSqr(target);
        if (attackCooldown > 0 || distance >= BEAM_DISTANCE_SQR || !getSensing().hasLineOfSight(target)) {
            return;
        }
        attackCooldown = ATTACK_INTERVAL;
        swing(InteractionHand.MAIN_HAND);
        if (distance < TOUCH_DISTANCE_SQR) {
            doHurtTarget(target);
            return;
        }
        ChunkRadiation.increase(level, blockPosition(), BEAM_FALLOUT, BEAM_FALLOUT_LIMIT);
        target.hurt(level.damageSources().source(HbmDamageTypes.RADIATION, this), BEAM_DAMAGE);
        playAmbientSound();
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (first && dead && isLeader() && level() instanceof ServerLevel level) {
            reward(level, "bossmeltdown", HbmItems.COIN_RADIATION.get(), REWARD_RANGE);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CLICKS[random.nextInt(CLICKS.length)];
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HbmSoundEvents.STEP_METAL;
    }

    /** Gets close, but does not need to. */
    private final class AttackGoal extends MeleeAttackGoal {
        private AttackGoal() {
            super(RadiationBeastEntity.this, 1.0D, false);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (level() instanceof ServerLevel level) {
                attack(level, target);
            }
        }
    }
}
