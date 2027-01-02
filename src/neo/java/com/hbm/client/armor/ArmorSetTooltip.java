package com.hbm.client.armor;

import com.hbm.armor.ArmorSet;
import com.hbm.armor.ArmorSet.Feature;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ArmorSetTooltip {
    private ArmorSetTooltip() {
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ArmorSet set = ArmorSet.of(event.getItemStack());
        if (set == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        for (ArmorSet.Effect effect : set.effects()) {
            MutableComponent name = Component.translatable(effect.effect().value().getDescriptionId());
            if (effect.amplifier() > 0) {
                name.append(" ").append(effect.amplifier() < 10 ? Component.translatable("potion.potency." + effect.amplifier()) : Component.literal("" + (effect.amplifier() + 1)));
            }
            lines.add(name.withStyle(ChatFormatting.AQUA));
        }
        set.resistances().forEach((type, factor) -> {
            String key = "armor.damage." + type.id().toLanguageKey();
            Component name = Component.translatableWithFallback(key, type.id().getPath().replace('_', ' '));
            lines.add(factor <= 0.0F ? line("armor.nullDamage", ChatFormatting.RED, name) : line("armor.damageModifier", ChatFormatting.RED, number(factor), name));
        });
        ArmorSet.Protection protection = set.protection();
        add(lines, protection.explosions() != 1.0F, "armor.blastProtection", protection.explosions());
        add(lines, protection.projectiles() != 1.0F, "armor.projectileProtection", protection.projectiles());
        add(lines, protection.cap().isPresent(), "armor.cap", protection.cap().orElse(0.0F));
        add(lines, protection.modifier() != 1.0F, "armor.modifier", protection.modifier());
        add(lines, protection.threshold() > 0.0F, "armor.threshold", protection.threshold());
        add(lines, protection.yield().isPresent(), "armor.yield", protection.yield().orElse(0.0F));
        for (Feature feature : Feature.values()) {
            if (set.has(feature)) {
                lines.add(line(feature.translationKey(), switch (feature) {
                    case GEIGER, HUD -> ChatFormatting.GOLD;
                    case FIREPROOF, DEFLECTS, HARD_LANDING, VATS, THERMAL -> ChatFormatting.RED;
                    default -> ChatFormatting.YELLOW;
                }));
            }
        }
        if (!lines.isEmpty()) {
            event.getToolTip().add(Component.translatable("armor.fullSetBonus").withStyle(ChatFormatting.GOLD));
            event.getToolTip().addAll(lines);
        }
    }

    private static void add(List<Component> lines, boolean shown, String key, float value) {
        if (shown) {
            lines.add(line(key, ChatFormatting.YELLOW, number(value)));
        }
    }

    private static Component line(String key, ChatFormatting color, Object... arguments) {
        return Component.literal("  ").append(Component.translatable(key, arguments)).withStyle(color);
    }

    private static String number(float value) {
        return value == (int) value ? Integer.toString((int) value) : String.format(Locale.ROOT, "%s", value);
    }
}
