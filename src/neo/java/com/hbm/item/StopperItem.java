package com.hbm.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Stops whoever is hit with it. */
public class StopperItem extends LoreItem {
    private static final int DURATION = 30 * 20;

    public StopperItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide()) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DURATION, 9), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DURATION, 9), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, DURATION, 9), attacker);
        }
        return true;
    }
}
