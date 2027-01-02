package com.hbm.item;

import com.hbm.watz.WatzFuel;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Locale;

/** Shows what the data map says about a pellet, and how much of it is left. */
public class WatzPelletItem extends Item {
    private static final int BAR_WIDTH = 13;

    public WatzPelletItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        WatzFuel fuel = WatzFuel.of(stack);
        return fuel != null && fuel.depletion(stack) > 0.0D;
    }

    private static float remaining(ItemStack stack) {
        WatzFuel fuel = WatzFuel.of(stack);
        return fuel == null ? 0.0F : 1.0F - (float) fuel.depletion(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(BAR_WIDTH * remaining(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(remaining(stack) / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        WatzFuel fuel = WatzFuel.of(stack);
        if (fuel == null) {
            return;
        }
        if (fuel.passiveFlux() > 0.0D) {
            tooltip.add(Component.translatable("watz.hbm.self_igniting").withStyle(ChatFormatting.RED));
        }
        tooltip.add(Component.translatable("watz.hbm.depletion", String.format(Locale.ROOT, "%.1f", fuel.depletion(stack) * 100.0D)).withStyle(ChatFormatting.GREEN));
        fuel.reaction().ifPresent(curve -> {
            tooltip.add(line("watz.hbm.base_flux", ChatFormatting.YELLOW, number(fuel.passiveFlux())));
            tooltip.add(line("watz.hbm.reaction", ChatFormatting.YELLOW, curve.formula()));
            tooltip.add(line("watz.hbm.reaction_type", ChatFormatting.YELLOW, curve.shape().description()));
        });
        fuel.heatDivisor().ifPresent(curve -> tooltip.add(line("watz.hbm.heat_divisor", ChatFormatting.RED, curve.formula() + " TU⁻¹")));
        if (fuel.heatPerFlux() > 0.0D) {
            tooltip.add(line("watz.hbm.heat_per_flux", ChatFormatting.GOLD, number(fuel.heatPerFlux()) + " TU"));
        }
        fuel.absorption().ifPresent(curve -> tooltip.add(line("watz.hbm.absorption", ChatFormatting.GOLD, curve.formula() + " TU")));
        if (fuel.mudPerFlux() > 0.0D) {
            tooltip.add(line("watz.hbm.mud", ChatFormatting.DARK_GREEN, number(fuel.mudPerFlux()) + " mB"));
        }
    }

    private static MutableComponent line(String key, ChatFormatting color, Object value) {
        Component shown = value instanceof Component component ? component : Component.literal(value.toString()).withStyle(ChatFormatting.WHITE);
        return Component.translatable(key, shown).withStyle(color);
    }

    private static String number(double value) {
        return new java.text.DecimalFormat("#,##0.######", java.text.DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }
}
