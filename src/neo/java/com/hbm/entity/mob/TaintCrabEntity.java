package com.hbm.entity.mob;

import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMobEffects;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What a Tesla crab grows into: a stronger coil, a machine gun and taint for everybody who gets close. */
public class TaintCrabEntity extends TeslaCrabEntity {
    private static final double TAINT_RANGE = 5.0D;
    private static final int TAINT_DURATION = 30;

    public TaintCrabEntity(EntityType<? extends TaintCrabEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return CyberCrabEntity.createAttributes().add(Attributes.MAX_HEALTH, 25.0D).add(Attributes.FOLLOW_RANGE, 50.0D);
    }

    @Override
    protected boolean panics() {
        return false;
    }

    @Override
    protected RangedAttackGoal attackGoal() {
        return new RangedAttackGoal(this, 0.5D, 5, 5, 50.0F);
    }

    @Override
    public double arcRange() {
        return 10.0D;
    }

    @Override
    public double coilHeight() {
        return 1.25D;
    }

    @Override
    public float charge() {
        return 15.0F;
    }

    @Override
    protected float explosionPower() {
        return 3.0F;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive()) {
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(TAINT_RANGE), entity -> !(entity instanceof CyberCrabEntity) && !entity.isSpectator())) {
                victim.addEffect(new MobEffectInstance(HbmMobEffects.TAINT, TAINT_DURATION));
            }
        }
    }

    @Override
    protected void shoot(ServerLevel level, LivingEntity target) {
        Vec3 from = getEyePosition();
        Vec3 path = target.getBoundingBox().getCenter().subtract(from);
        BulletImpact.fire(level, this, HbmItems.AMMO_50BMG_STAR.get(), from, path, 1.0F, 0.0F);
        Vec3 flame = path.normalize().scale(0.3D);
        level.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 0, flame.x, flame.y, flame.z, 1.0D);
        playSound(HbmSoundEvents.WEAPON_SAW_SHOOT, 1.0F, 0.5F);
    }
}
