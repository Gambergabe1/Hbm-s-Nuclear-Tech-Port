package com.hbm.item.rbmk;

import com.hbm.rbmk.RBMKFuel;
import com.hbm.rbmk.RBMKFuelState;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

public class RBMKFuelRodItem extends Item {
    private final String fullName;
    private final RBMKFuel fuel;
    private final Supplier<? extends Item> pellet;

    public RBMKFuelRodItem(Properties properties, String fullName, RBMKFuel fuel, Supplier<? extends Item> pellet) {
        super(properties);
        this.fullName = fullName;
        this.fuel = fuel;
        this.pellet = pellet;
    }

    public RBMKFuel fuel() {
        return fuel;
    }

    public Item pellet() {
        return pellet.get();
    }

    public RBMKFuelState state(ItemStack stack) {
        RBMKFuelState state = stack.get(HbmDataComponents.RBMK_FUEL);
        return state != null ? state : fuel.freshState();
    }

    public static void setState(ItemStack stack, RBMKFuelState state) {
        stack.set(HbmDataComponents.RBMK_FUEL, state);
    }

    public double enrichment(ItemStack stack) {
        return fuel.enrichment(state(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return enrichment(stack) < 1.0D;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.clamp((int) Math.round(13.0D * enrichment(stack)), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) Mth.clamp(enrichment(stack), 0.0D, 1.0D) / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        RBMKFuelState state = state(stack);
        tooltip.add(Component.literal(fullName).withStyle(ChatFormatting.ITALIC));
        if (fuel.isSelfIgniting()) {
            tooltip.add(Component.translatable("trait.rbmk.source").withStyle(ChatFormatting.RED));
        }
        line(tooltip, ChatFormatting.GREEN, "depletion", round((1.0D - fuel.enrichment(state)) * 100.0D, 1000) + "%");
        line(tooltip, ChatFormatting.DARK_PURPLE, "xenon", round(state.xenon(), 1000) + "%");
        line(tooltip, ChatFormatting.BLUE, "splitsWith", fuel.splitsWith().displayName());
        line(tooltip, ChatFormatting.BLUE, "splitsInto", fuel.splitsInto().displayName());
        line(tooltip, ChatFormatting.YELLOW, "fluxFunc", Component.literal(fuel.describeFunction(state)).withStyle(ChatFormatting.WHITE));
        line(tooltip, ChatFormatting.YELLOW, "funcType", Component.translatable(fuel.function().titleKey));
        line(tooltip, ChatFormatting.YELLOW, "xenonGen", Component.literal("x * " + fuel.xenonGeneration()).withStyle(ChatFormatting.WHITE));
        line(tooltip, ChatFormatting.YELLOW, "xenonBurn", Component.literal("x² / " + fuel.xenonBurn()).withStyle(ChatFormatting.WHITE));
        line(tooltip, ChatFormatting.GOLD, "heat", fuel.heatPerFlux() + "°C");
        line(tooltip, ChatFormatting.GOLD, "diffusion", fuel.diffusion() + "¹/²");
        line(tooltip, ChatFormatting.RED, "skinTemp", round(state.hullHeat(), 10) + "°C");
        line(tooltip, ChatFormatting.RED, "coreTemp", round(state.coreHeat(), 10) + "°C");
        line(tooltip, ChatFormatting.DARK_RED, "melt", fuel.meltingPoint() + "°C");
        line(tooltip, ChatFormatting.DARK_RED, "meltdown", round(state.meltdown(), 1000) + "%");
    }

    private static void line(List<Component> tooltip, ChatFormatting color, String key, Object value) {
        tooltip.add(Component.translatable("trait.rbmk." + key, value).withStyle(color));
    }

    private static double round(double value, int precision) {
        return Math.floor(value * precision) / precision;
    }
}
