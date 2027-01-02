package com.hbm.item;

import com.hbm.reactor.FuelRod;
import com.hbm.util.ShortNumber;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

/** Shows what the data map says about a rod, and how much of it is left. */
public class FuelRodItem extends Item {
    private static final int BAR_WIDTH = 13;

    private final Supplier<? extends Item> empty;

    public FuelRodItem(Properties properties, Supplier<? extends Item> empty) {
        super(properties);
        this.empty = empty;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return new ItemStack(empty.get());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return FuelRod.used(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(BAR_WIDTH * (float) FuelRod.remaining(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) FuelRod.remaining(stack) / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        FuelRod rod = FuelRod.of(stack);
        if (rod == null) {
            return;
        }
        tooltip.add(Component.literal("[").append(Component.translatable("trait.reactorrod")).append("]").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(" ").append(Component.translatable("desc.generates")).append(" " + rod.heat() + " ").append(Component.translatable("desc.heatpt")).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal(" ").append(Component.translatable("desc.lasts")).append(" " + ShortNumber.format(rod.life() - FuelRod.used(stack)) + " ").append(Component.translatable("desc.ticks")).withStyle(ChatFormatting.YELLOW));
    }
}
