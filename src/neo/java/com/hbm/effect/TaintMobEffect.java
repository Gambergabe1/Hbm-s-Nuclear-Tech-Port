package com.hbm.effect;

import com.hbm.entity.mob.TaintedCreeperEntity;
import com.hbm.registry.HbmDamageTypes;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Hurts at irregular intervals, except for those who are made of it. */
public final class TaintMobEffect extends MobEffect {
    private static final int CHANCE = 80;

    public TaintMobEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (!(livingEntity instanceof TaintedCreeperEntity) && livingEntity.getRandom().nextInt(CHANCE) == 0) {
            livingEntity.hurt(livingEntity.damageSources().source(HbmDamageTypes.TAINT), amplifier + 1.0F);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
