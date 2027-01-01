package com.hbm.effect;

import com.hbm.util.HbmEffectUtil;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Gives one RAD/s per level. */
public final class RadiationMobEffect extends MobEffect {
    private static final int INTERVAL = 20;

    public RadiationMobEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (!livingEntity.level().isClientSide()) {
            HbmEffectUtil.applyRadiation(livingEntity, amplifier + 1.0F);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % INTERVAL == 0;
    }
}
