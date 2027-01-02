package com.hbm.item;

import net.minecraft.world.item.ItemStack;

/** A tool that runs on energy instead of wearing out. Without any it is no better than a bare hand. */
public interface PoweredTool extends EnergyItem {
    /** What breaking one block takes, in HE. */
    int getConsumption();

    default boolean hasPower(ItemStack stack) {
        return getStoredEnergy(stack) >= getConsumption();
    }
}
