package com.hbm.darkfusion;

import com.hbm.HbmNuclearTech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;
import java.util.Locale;

/** Explains what items do in a dark fusion core. */
public final class DarkFusionTooltip {
    private static final String KEY = "desc.hbm.dfc.";

    private DarkFusionTooltip() {
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        DarkFusionCatalyst catalyst = DarkFusionCatalyst.of(stack);
        if (catalyst != null) {
            MutableComponent bonus = Component.literal(String.format(Locale.US, "%+,d SPK", catalyst.powerBonus()));
            tooltip.add(Component.translatable(KEY + "power_bonus", bonus.withStyle(catalyst.powerBonus() < 0L ? ChatFormatting.RED : ChatFormatting.GREEN)));
            addFactor(tooltip, "power", catalyst.power(), true);
            addFactor(tooltip, "heat", catalyst.heat(), false);
            addFactor(tooltip, "fuel", catalyst.fuel(), false);
        }
        DarkFusionCore core = DarkFusionCore.of(stack);
        if (core != null) {
            addLore(tooltip, stack);
            tooltip.add(Component.translatable(KEY + "core").withStyle(ChatFormatting.DARK_AQUA));
            tooltip.add(Component.translatable(KEY + "core_power", core.power()).withStyle(ChatFormatting.AQUA));
            addFactor(tooltip, "heat", core.heat(), false);
            addFactor(tooltip, "fuel", core.fuel(), false);
        }
        StabilizerLens lens = StabilizerLens.of(stack);
        if (lens != null) {
            long left = lens.durability() - StabilizerLens.wear(stack);
            tooltip.add(Component.translatable(
                KEY + "durability", String.format(Locale.US, "%,d", left), String.format(Locale.US, "%,d", lens.durability()),
                String.format(Locale.US, "%.2f", 100.0D * left / lens.durability())
            ).withStyle(ChatFormatting.DARK_AQUA));
            addFactor(tooltip, "field", lens.field(), true);
            addFactor(tooltip, "drain", lens.drain(), false);
        }
        FluidUtil.getFluidContained(stack).map(DarkFusionFuel::of).ifPresent(fuel -> addFuel(tooltip, fuel));
    }

    public static void addFuel(List<Component> tooltip, DarkFusionFuel fuel) {
        tooltip.add(Component.literal("[").append(Component.translatable("trait.dfcFuel")).append("]").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal(" ").append(Component.translatable("trait.dfcFuel.desc", fuel.percent())));
    }

    private static void addFactor(List<Component> tooltip, String name, float factor, boolean moreIsBetter) {
        ChatFormatting color = factor == 1.0F ? ChatFormatting.GRAY : factor > 1.0F == moreIsBetter ? ChatFormatting.GREEN : ChatFormatting.RED;
        tooltip.add(Component.translatable(KEY + name, Component.literal(String.format(Locale.US, "%+d%%", Math.round(factor * 100.0F) - 100)).withStyle(color)));
    }

    private static void addLore(List<Component> tooltip, ItemStack stack) {
        ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String key = "desc." + HbmNuclearTech.MODID + "." + item.getPath();
        if (item.getNamespace().equals(HbmNuclearTech.MODID) && Language.getInstance().has(key)) {
            Component.translatable(key).getString().lines().forEach(line -> tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY)));
        }
    }
}
