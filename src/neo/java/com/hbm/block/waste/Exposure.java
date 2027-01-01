package com.hbm.block.waste;

import com.hbm.registry.HbmMobEffects;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * What walking on a contaminated block does.
 *
 * @param seconds  how long it lasts after stepping off
 * @param strength how much radiation it gives, in RAD/s; zero for none
 */
public record Exposure(int seconds, int strength) {
    public static final Exposure NONE = new Exposure(0, 0);

    public void apply(Entity entity) {
        if (strength > 0 && entity instanceof LivingEntity living && !living.level().isClientSide() && !HbmEffectUtil.isRadiationImmune(living)) {
            prolong(living, HbmMobEffects.RADIATION, seconds, strength - 1);
        }
    }

    /** Renews an effect about once a second instead of every tick. */
    static void prolong(LivingEntity living, Holder<MobEffect> effect, int seconds, int amplifier) {
        MobEffectInstance active = living.getEffect(effect);
        if (active == null || active.getAmplifier() < amplifier || active.getAmplifier() == amplifier && active.getDuration() < seconds * 20 - 20) {
            living.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
        }
    }

    static void chill(Entity entity) {
        if (entity instanceof LivingEntity living && !living.level().isClientSide()) {
            prolong(living, MobEffects.MOVEMENT_SLOWDOWN, 120, 2);
        }
    }

    static void sicken(Entity entity) {
        if (entity instanceof LivingEntity living && !living.level().isClientSide()) {
            prolong(living, MobEffects.CONFUSION, 5, 0);
        }
    }
}
