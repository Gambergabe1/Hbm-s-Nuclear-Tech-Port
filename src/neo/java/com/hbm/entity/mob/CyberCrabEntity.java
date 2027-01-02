package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shoots at everything from a distance and blows up when it breaks. Does not like water. */
public class CyberCrabEntity extends Monster implements RangedAttackMob, IRadiationImmune {
    private static final ResourceKey<Ammunition> BOLT = Ammunition.projectile("cyber_crab_bolt");
    private static final int TARGET_CHANCE = 3;

    public CyberCrabEntity(EntityType<? extends CyberCrabEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 4.0D).add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    protected void registerGoals() {
        if (panics()) {
            goalSelector.addGoal(0, new PanicGoal(this, 0.75D));
        }
        goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.5D));
        goalSelector.addGoal(4, attackGoal());
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, TARGET_CHANCE, true, false, null));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Mob.class, TARGET_CHANCE, true, false,
            entity -> !(entity instanceof CyberCrabEntity) && !(entity instanceof Creeper)));
    }

    protected boolean panics() {
        return true;
    }

    protected RangedAttackGoal attackGoal() {
        return new RangedAttackGoal(this, 0.5D, 60, 80, 15.0F);
    }

    /** How much health it gets out of an electric arc. */
    public float charge() {
        return 0.1F;
    }

    protected float explosionPower() {
        return 0.1F;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (level() instanceof ServerLevel level) {
            shoot(level, target);
        }
    }

    protected void shoot(ServerLevel level, LivingEntity target) {
        Vec3 from = getEyePosition();
        BulletImpact.fire(level, this, BOLT, from, target.getBoundingBox().getCenter().subtract(from), 1.0F, 0.015F);
        playSound(HbmSoundEvents.WEAPON_SAW_SHOOT, 1.0F, 2.0F);
    }

    /** It only ever shoots. */
    @Override
    public boolean doHurtTarget(Entity target) {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(HbmDamageTypes.TAU);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isAlive() && (isInWaterRainOrBubble() || isOnFire())) {
            hurt(damageSources().generic(), 10.0F);
        }
    }

    /** Nothing is left of it. */
    @Override
    protected void tickDeath() {
        if (!level().isClientSide && !isRemoved()) {
            remove(RemovalReason.KILLED);
            level().explode(this, getX(), getY(), getZ(), explosionPower(), Level.ExplosionInteraction.MOB);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HbmSoundEvents.ENTITY_CYBERCRAB;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HbmSoundEvents.ENTITY_CYBERCRAB;
    }
}
