package com.hbm.radiation;

import com.hbm.armor.HbmHazardClass;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** MK Unicorn, which spreads through the air and on items and kills after three hours, and what dust does to lungs. */
public final class Disease {
    private static final int MINUTE = 60 * 20;
    private static final int HOUR = 60 * MINUTE;
    /** How long someone who catches the virus lives. */
    public static final int CONTAGION = 3 * HOUR;
    /** How much asbestos or coal dust makes a pair of lungs useless. */
    public static final int MAX_LUNG_DAMAGE = HOUR;

    private Disease() {
    }

    public static void infect(LivingEntity living) {
        HbmLivingData data = HbmAttachmentAccess.living(living);
        if (data.getContagion() <= 0) {
            data.setContagion(CONTAGION);
        }
    }

    public static void tick(ServerLevel level, LivingEntity living, HbmLivingData data) {
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            data.setContagion(0);
            data.setAsbestos(0);
            data.setBlacklung(0);
            return;
        }
        if (living instanceof Player player) {
            touchItems(player, data.getContagion() > 0);
        }
        if (data.getContagion() > 0) {
            ail(level, living, data);
        }
        if (data.getAsbestos() > 0 || data.getBlacklung() > 0) {
            cough(level, living, data);
        }
    }

    /** Whoever is infected leaves the virus on what they carry, and whoever carries such an item catches it. */
    private static void touchItems(Player player, boolean infected) {
        RandomSource random = player.getRandom();
        ItemStack stack = random.nextInt(100) == 0
            ? player.getInventory().armor.get(random.nextInt(4))
            : player.getInventory().items.get(random.nextInt(player.getInventory().items.size()));
        if (stack.isEmpty() || infected == stack.has(HbmDataComponents.CONTAMINATED) || HbmEffectUtil.isProtectedFrom(player, HbmHazardClass.BACTERIA)) {
            return;
        }
        if (infected) {
            stack.set(HbmDataComponents.CONTAMINATED, Unit.INSTANCE);
        } else {
            infect(player);
        }
    }

    private static void ail(ServerLevel level, LivingEntity living, HbmLivingData data) {
        int contagion = data.getContagion() - 1;
        data.setContagion(contagion);
        RandomSource random = living.getRandom();
        if (contagion < CONTAGION - 5 * MINUTE && contagion % 20 == 0) {
            spread(level, living);
        }
        if (contagion < 2 * HOUR && random.nextInt(1000) == 0) {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        }
        if (contagion < HOUR && random.nextInt(100) == 0) {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 4));
        }
        if (contagion < 30 * MINUTE) {
            if (random.nextInt(400) == 0) {
                hurt(living, 1.0F);
            }
            int phase = (contagion + living.getId()) % 200;
            if (phase < 20) {
                vomit(level, living, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), 10);
                if (phase == 19) {
                    play(level, living, HbmSoundEvents.ENTITY_VOMIT);
                }
            }
        }
        if (contagion < 5 * MINUTE && random.nextInt(100) == 0) {
            hurt(living, 2.0F);
        }
        if (contagion == 0) {
            hurt(living, Float.MAX_VALUE);
        }
    }

    /** Rain carries it further. */
    private static void spread(ServerLevel level, LivingEntity living) {
        for (Entity other : level.getEntities(living, living.getBoundingBox().inflate(living.isInWaterOrRain() ? 16.0D : 2.0D))) {
            if (other instanceof LivingEntity victim && !HbmEffectUtil.isProtectedFrom(victim, HbmHazardClass.BACTERIA)) {
                infect(victim);
            } else if (other instanceof ItemEntity item) {
                item.getItem().set(HbmDataComponents.CONTAMINATED, Unit.INSTANCE);
            }
        }
    }

    private static void hurt(LivingEntity living, float amount) {
        living.hurt(living.damageSources().source(HbmDamageTypes.MKU), amount);
    }

    /** Dust that is breathed in every second; filters keep it out. */
    public static void breatheDust(LivingEntity living, float asbestos, float coal) {
        HbmLivingData data = HbmAttachmentAccess.living(living);
        if (asbestos > 0.0F && !HbmEffectUtil.isProtectedFrom(living, HbmHazardClass.PARTICLE_FINE)) {
            data.setAsbestos(Math.min(data.getAsbestos() + Math.max(1, Math.round(asbestos * 20.0F)), MAX_LUNG_DAMAGE));
        }
        if (coal > 0.0F && !HbmEffectUtil.isProtectedFrom(living, HbmHazardClass.PARTICLE_COARSE)) {
            data.setBlacklung(Math.min(data.getBlacklung() + Math.max(1, Math.round(coal * 20.0F)), MAX_LUNG_DAMAGE));
        }
    }

    private static void cough(ServerLevel level, LivingEntity living, HbmLivingData data) {
        // Lungs that are not too bad get rid of coal dust.
        if (data.getBlacklung() > 0 && data.getBlacklung() < MAX_LUNG_DAMAGE / 4) {
            data.setBlacklung(data.getBlacklung() - 1);
        }
        double coal = Math.min((double) data.getBlacklung() / MAX_LUNG_DAMAGE, 1.0D);
        double asbestos = Math.min((double) data.getAsbestos() / MAX_LUNG_DAMAGE, 1.0D);
        if (coal <= 0.25D && asbestos <= 0.25D) {
            return;
        }
        double total = 1.0D - (1.0D - coal) * (1.0D - asbestos);
        if (living.tickCount % 20 == 0) {
            int slowness = total > 0.8D ? 3 : total > 0.65D ? 2 : total > 0.45D ? 1 : 0;
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, slowness, false, false));
            if (total > 0.45D) {
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, total > 0.8D ? 6 : slowness, false, false));
            }
            if (total > 0.8D) {
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, false));
            }
            if (total > 0.65D && living.getRandom().nextInt(total > 0.8D ? 12 : 25) == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, total > 0.8D ? 2 : 0));
            }
        }
        int interval = Math.max((int) (1000.0D - 950.0D * total), 20);
        if (level.getGameTime() % interval == living.getId() % interval) {
            play(level, living, HbmSoundEvents.PLAYER_COUGH);
            if (Math.max(coal, asbestos) > 0.75D) {
                vomit(level, living, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), 5);
            }
            if (coal > 0.5D) {
                vomit(level, living, ParticleTypes.SMOKE, coal > 0.8D ? 50 : 10);
            }
        }
    }

    private static void play(ServerLevel level, LivingEntity living, SoundEvent sound) {
        level.playSound(null, living.getX(), living.getY(), living.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void vomit(ServerLevel level, LivingEntity living, ParticleOptions particle, int count) {
        if (!(living instanceof WaterAnimal)) {
            Vec3 mouth = living.getEyePosition().add(living.getLookAngle().scale(0.3D));
            level.sendParticles(particle, mouth.x, mouth.y - 0.2D, mouth.z, count, 0.05D, 0.05D, 0.05D, 0.05D);
        }
    }
}
