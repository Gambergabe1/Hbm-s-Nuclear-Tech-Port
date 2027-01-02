package com.hbm.item;

import com.hbm.util.ShortNumber;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Gives a little energy every tick and never runs out. */
public class SelfChargingBatteryItem extends Item implements EnergyItem {
    private final int rate;

    public SelfChargingBatteryItem(Properties properties, int rate) {
        super(properties);
        this.rate = rate;
    }

    @Override
    public int getCapacity() {
        return rate;
    }

    @Override
    public int getChargeRate() {
        return 0;
    }

    @Override
    public int getDischargeRate() {
        return rate;
    }

    @Override
    public void setStoredEnergy(ItemStack stack, int energy) {
    }

    @Override
    public Component chargeTooltip(ItemStack stack) {
        return (rate == Integer.MAX_VALUE ? Component.translatable("desc.infinitehe") : Component.literal(ShortNumber.format(rate * 20L) + "HE/s")).withStyle(ChatFormatting.YELLOW);
    }
}
