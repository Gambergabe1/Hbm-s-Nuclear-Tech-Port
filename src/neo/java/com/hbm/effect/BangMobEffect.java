package com.hbm.effect;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class BangMobEffect extends MobEffect {
    private static final float DAMAGE = 10_000.0F;
    private static final int FUSE = 10;

    public BangMobEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        target.hurt(target.damageSources().source(HbmDamageTypes.BANG), DAMAGE * (amplifier + 1));
        target.level().playSound(null, target.blockPosition(), HbmSoundEvents.WEAPON_LASER_BANG, SoundSource.AMBIENT, 100.0F, 1.0F);
        ExplosionLarge.spawnParticles(target.level(), target.getX(), target.getY(), target.getZ(), 10);
        return false;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration <= FUSE;
    }
}
