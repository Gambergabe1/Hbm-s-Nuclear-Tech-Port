package com.hbm.item;

import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BatteryItem extends Item implements EnergyItem {

    private final int capacity;
    private final int chargeRate;
    private final int dischargeRate;

    public BatteryItem(Properties properties, int capacity, int chargeRate, int dischargeRate) {
        super(properties);
        this.capacity = Math.max(0, capacity);
        this.chargeRate = Math.max(0, chargeRate);
        this.dischargeRate = Math.max(0, dischargeRate);
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public int getChargeRate() {
        return chargeRate;
    }

    @Override
    public int getDischargeRate() {
        return dischargeRate;
    }

    public ItemStack createEmptyStack() {
        ItemStack stack = new ItemStack(this);
        setStoredEnergy(stack, 0);
        return stack;
    }

    public IEnergyStorage createEnergyStorage(ItemStack stack) {
        return new Storage(this, stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        int charge = getStoredEnergy(stack);
        tooltipComponents.add(
            Component.translatable("desc.energystore")
                .append(Component.literal(" " + formatNumber(charge) + "/" + formatNumber(capacity) + " HE"))
                .withStyle(ChatFormatting.GOLD)
        );
        tooltipComponents.add(
            Component.translatable("desc.energychargerate")
                .append(Component.literal(" " + formatNumber(chargeRate * 20) + " HE/s"))
                .withStyle(ChatFormatting.GREEN)
        );
        tooltipComponents.add(
            Component.translatable("desc.energydchargerate")
                .append(Component.literal(" " + formatNumber(dischargeRate * 20) + " HE/s"))
                .withStyle(ChatFormatting.RED)
        );
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (capacity <= 0) {
            return 0;
        }
        return Math.round(13.0F * ((float) getStoredEnergy(stack) / (float) capacity));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x00D65A;
    }

    private static String formatNumber(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
