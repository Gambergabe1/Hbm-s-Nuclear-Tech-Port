package com.hbm.util;

import com.hbm.HbmNuclearTech;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.config.RadiationConfig;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.radiation.Digamma;
import com.hbm.radiation.Disease;
import com.hbm.radiation.Instability;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmTags;
import com.google.common.collect.Iterables;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HazardHandler {
    /** Enough to notice, even if it does not hurt yet. */
    private static final float RADIATION_POISONING = 100.0F;

    private static final TagKey<Item> SHIELDS_EYES =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "shields_eyes"));
    private static final float MIN_MUTATION_RADS = 100.0F;

    private HazardHandler() {
    }

    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }

        HbmLivingData data = HbmAttachmentAccess.living(living);

        if (living.tickCount % 20 == 0) {
            if (RadiationConfig.itemHazardsEnabled()) {
                applyItemHazards(living);
            }
            HbmEffectUtil.applyRadiation(living, ChunkRadiation.at(living.level(), living.blockPosition()));
            data.updateEnvironmentRads();
            if (living instanceof Mob mob && mutate(mob, data.getRads())) {
                return;
            }
        }

        // Process contamination effects
        List<HbmLivingData.ContaminationEffect> effects = data.getContaminationEffects();
        if (!effects.isEmpty()) {
            List<HbmLivingData.ContaminationEffect> newEffects = new ArrayList<>();
            for (HbmLivingData.ContaminationEffect effect : effects) {
                if (effect.time() > 0) {
                    float rad = effect.currentRadiation();
                    if (effect.ignoreArmor()) {
                        data.increaseRads(rad);
                    } else {
                        HbmEffectUtil.applyRadiation(living, rad);
                    }

                    newEffects.add(new HbmLivingData.ContaminationEffect(
                        effect.maxRadiation(),
                        effect.maxTime(),
                        effect.time() - 1,
                        effect.ignoreArmor()
                    ));
                }
            }
            data.setContaminationEffects(newEffects);
        }

        // Radiation passive drain (very slow)
        if (living.tickCount % 20 == 0) {
            data.decreaseRads(RadiationConfig.passiveDrainPerSecond());
        }

        Disease.tick((ServerLevel) living.level(), living, data);
        Digamma.tick((ServerLevel) living.level(), living, data.getDigamma());

        // Apply radiation effects
        float rads = data.getRads();
        if (rads >= RADIATION_POISONING && living.tickCount % 20 == 0 && living instanceof ServerPlayer player) {
            HbmAdvancements.award(player, "achradpoison");
        }
        if (rads > RadiationConfig.hungerThreshold()) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 40, 0, false, false));
        }
        if (rads > RadiationConfig.weaknessThreshold()) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false));
        }
        if (rads > RadiationConfig.slownessThreshold()) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false));
            living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0, false, false));
        }
        if (rads > RadiationConfig.poisonThreshold()) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0, false, false));
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, false));
        }
        if (rads > RadiationConfig.damageThreshold()) {
            if (living.tickCount % 20 == 0) {
                living.hurt(living.damageSources().source(HbmDamageTypes.RADIATION), RadiationConfig.damagePerSecond());
            }
        }
    }

    private static void applyItemHazards(LivingEntity living) {
        Iterable<ItemStack> stacks = living instanceof Player player
            ? Iterables.concat(player.getInventory().items, player.getInventory().armor, player.getInventory().offhand)
            : living.getAllSlots();
        float radiation = 0.0F;
        float heat = 0.0F;
        float digamma = 0.0F;
        boolean blinding = false;
        float asbestos = 0.0F;
        float coal = 0.0F;
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                HbmDataMaps.Hazards hazards = HbmDataMaps.hazards(stack);
                radiation += (hazards.radiation() + stack.getOrDefault(HbmDataComponents.ITEM_RADIATION, 0.0F)) * stack.getCount();
                heat = Math.max(heat, hazards.heat());
                blinding |= hazards.blinding();
                asbestos += hazards.asbestos() * stack.getCount();
                coal += hazards.coal() * stack.getCount();
                digamma += hazards.digamma() * stack.getCount();
                Instability.age((ServerLevel) living.level(), living, stack);
            }
        }
        if (living.isHolding(stack -> stack.is(HbmTags.REACHERS))) {
            radiation = Math.min(radiation, (float) Math.sqrt(radiation));
            heat = 0.0F;
        }
        HbmEffectUtil.applyRadiation(living, radiation);
        Digamma.apply(living, digamma);
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        Disease.breatheDust(living, asbestos, coal);
        if (heat > 0.0F && !living.isInWaterRainOrBubble()) {
            living.igniteForSeconds(heat);
        }
        if (blinding && !living.getItemBySlot(EquipmentSlot.HEAD).is(SHIELDS_EYES)) {
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
        }
    }

    /** Creepers start to glow, cows grow mushrooms. */
    private static boolean mutate(Mob mob, float rads) {
        if (rads < MIN_MUTATION_RADS) {
            return false;
        }
        HbmDataMaps.Mutation mutation = HbmDataMaps.mutation(mob.getType());
        if (mutation == null || rads < mutation.rads() || !(mutation.into().create(mob.level()) instanceof Mob)) {
            return false;
        }
        if (mob.getRandom().nextFloat() >= mutation.chance()) {
            mob.hurt(mob.damageSources().source(HbmDamageTypes.RADIATION), 100.0F);
            return true;
        }
        @SuppressWarnings("unchecked")
        EntityType<? extends Mob> into = (EntityType<? extends Mob>) mutation.into();
        return mob.convertTo(into, true) != null;
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        HbmDataMaps.Hazards hazards = HbmDataMaps.hazards(stack);
        float radiation = hazards.radiation() + stack.getOrDefault(HbmDataComponents.ITEM_RADIATION, 0.0F);
        if (radiation > 0.0F) {
            event.getToolTip().add(trait("trait.radioactive", ChatFormatting.GREEN));
            event.getToolTip().add(Component.literal(" " + format(radiation) + " ").append(Component.translatable("desc.rads")).withStyle(ChatFormatting.YELLOW));
            if (stack.getCount() > 1) {
                event.getToolTip().add(Component.literal(" ").append(Component.translatable("desc.stack"))
                    .append(" " + format(radiation * stack.getCount()) + " ").append(Component.translatable("desc.rads")).withStyle(ChatFormatting.YELLOW));
            }
        }
        if (hazards.heat() > 0.0F) {
            event.getToolTip().add(trait("trait.hot", ChatFormatting.GOLD));
        }
        if (hazards.asbestos() > 0.0F) {
            event.getToolTip().add(trait("trait.asbestos", ChatFormatting.WHITE).append(" " + format(hazards.asbestos() * stack.getCount())));
        }
        if (hazards.coal() > 0.0F) {
            event.getToolTip().add(trait("trait.coal", ChatFormatting.DARK_GRAY).append(" " + format(hazards.coal() * stack.getCount())));
        }
        if (hazards.blinding()) {
            event.getToolTip().add(trait("trait.blinding", ChatFormatting.DARK_AQUA));
        }
        if (hazards.digamma() > 0.0F) {
            event.getToolTip().add(trait("trait.digamma", ChatFormatting.RED));
            event.getToolTip().add(Component.literal(" " + format(hazards.digamma() * 1000.0F) + " ").append(Component.translatable("desc.digammaed")).withStyle(ChatFormatting.DARK_RED));
            if (stack.getCount() > 1) {
                event.getToolTip().add(Component.literal(" ").append(Component.translatable("desc.stack"))
                    .append(" " + format(hazards.digamma() * 1000.0F * stack.getCount()) + " ").append(Component.translatable("desc.digammaed")).withStyle(ChatFormatting.DARK_RED));
            }
        }
        if (hazards.explosionRadius() > 0) {
            Instability.addTooltip(event.getToolTip(), stack, hazards.explosionRadius());
        }
    }

    private static net.minecraft.network.chat.MutableComponent trait(String key, ChatFormatting color) {
        return Component.literal("[").append(Component.translatable(key)).append("]").withStyle(color);
    }

    private static String format(float rads) {
        return new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(rads);
    }
}
