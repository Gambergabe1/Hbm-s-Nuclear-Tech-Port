package com.hbm.radiation;

import com.hbm.HbmNuclearTech;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmMobEffects;
import com.hbm.registry.HbmTags;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

/** Digamma radiation takes half of the health with every DRX, and it never wears off by itself. */
public final class Digamma {
    private static final ResourceLocation HEALTH_MODIFIER = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "digamma");
    private static final float LETHAL = 10.0F;
    private static final float NOTICEABLE = 0.01F;
    /** Players are safe for a moment after they have joined. */
    private static final int GRACE_TICKS = 200;

    private Digamma() {
    }

    /** Exposes a creature to it, unless it is protected. */
    public static void apply(LivingEntity living, float amount) {
        if (amount <= 0.0F || living instanceof Ocelot || living.hasEffect(HbmMobEffects.STABILITY)) {
            return;
        }
        if (living instanceof Player player
            && (player.isCreative() || player.isSpectator() || player.tickCount < GRACE_TICKS || HbmTags.wearsFully(player, HbmTags.DIGAMMA_PROTECTION))) {
            return;
        }
        HbmLivingData data = HbmAttachmentAccess.living(living);
        data.setDigamma(Math.min(data.getDigamma() + amount, LETHAL));
    }

    /** Has to be called every tick. */
    public static void tick(ServerLevel level, LivingEntity living, float digamma) {
        if (digamma >= NOTICEABLE && living.getRandom().nextInt(Math.max(10 - (int) digamma, 1)) == 0) {
            spawnDust(level, living, 1);
        }
        if (living.tickCount % 20 != 0) {
            return;
        }
        updateHealth(living, digamma);
        if (living instanceof ServerPlayer player) {
            award(player, digamma);
        }
        if (digamma >= LETHAL && living.isAlive()) {
            living.setAbsorptionAmount(0.0F);
            living.hurt(living.damageSources().source(HbmDamageTypes.DIGAMMA), Float.MAX_VALUE);
            spawnDust(level, living, 50);
        }
    }

    private static void updateHealth(LivingEntity living, float digamma) {
        AttributeInstance health = living.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        if (digamma <= 0.0F) {
            health.removeModifier(HEALTH_MODIFIER);
        } else {
            health.addOrUpdateTransientModifier(new AttributeModifier(HEALTH_MODIFIER, Math.pow(0.5D, digamma) - 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void award(ServerPlayer player, float digamma) {
        if (digamma > 0.0F) {
            HbmAdvancements.award(player, "digammasee");
        }
        if (digamma >= 2.0F) {
            HbmAdvancements.award(player, "digammafeel");
        }
        if (digamma >= LETHAL) {
            HbmAdvancements.award(player, "digammaknow");
        }
    }

    private static void spawnDust(ServerLevel level, LivingEntity living, int count) {
        level.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SOUL_SAND.defaultBlockState()),
            living.getX(), living.getY(0.5D), living.getZ(), count, living.getBbWidth() / 2.0D, living.getBbHeight() / 4.0D, living.getBbWidth() / 2.0D, 0.0D
        );
    }
}
