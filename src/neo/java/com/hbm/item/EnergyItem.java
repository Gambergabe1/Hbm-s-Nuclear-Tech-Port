package com.hbm.item;

import com.hbm.registry.HbmDataComponents;
import com.hbm.util.ShortNumber;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** An item that holds energy. One that has never been used is full. */
public interface EnergyItem {
    int getCapacity();

    /** Including whatever is built into it. */
    default int getCapacity(ItemStack stack) {
        return getCapacity();
    }

    int getChargeRate();

    default int getDischargeRate() {
        return 0;
    }

    default int getStoredEnergy(ItemStack stack) {
        return stack.isEmpty() ? 0 : Mth.clamp(stack.getOrDefault(HbmDataComponents.ENERGY, getCapacity(stack)), 0, getCapacity(stack));
    }

    default void setStoredEnergy(ItemStack stack, int energy) {
        if (energy >= getCapacity(stack)) {
            stack.remove(HbmDataComponents.ENERGY);
        } else {
            stack.set(HbmDataComponents.ENERGY, Math.max(0, energy));
        }
    }

    /** Takes as much as there is, regardless of how fast the item can be discharged by others. */
    default void drain(ItemStack stack, int energy) {
        if (energy > 0) {
            setStoredEnergy(stack, getStoredEnergy(stack) - Math.min(energy, getStoredEnergy(stack)));
        }
    }

    default Component chargeTooltip(ItemStack stack) {
        int energy = getStoredEnergy(stack);
        float charge = (float) energy / getCapacity(stack);
        ChatFormatting color = charge > 0.75F ? ChatFormatting.GREEN : charge > 0.25F ? ChatFormatting.YELLOW : ChatFormatting.RED;
        return Component.translatable("desc.hbm.charge",
            Component.literal(ShortNumber.format(energy)).withStyle(color),
            Component.literal(ShortNumber.format(getCapacity(stack))).withStyle(ChatFormatting.DARK_GREEN));
    }

    record Storage(EnergyItem item, ItemStack stack) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int stored = getEnergyStored();
            int received = Mth.clamp(Math.min(maxReceive, item.getCapacity(stack) - stored), 0, item.getChargeRate());
            if (!simulate && received > 0) {
                item.setStoredEnergy(stack, stored + received);
            }
            return received;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int stored = getEnergyStored();
            int extracted = Mth.clamp(Math.min(maxExtract, stored), 0, item.getDischargeRate());
            if (!simulate && extracted > 0) {
                item.setStoredEnergy(stack, stored - extracted);
            }
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            return item.getStoredEnergy(stack);
        }

        @Override
        public int getMaxEnergyStored() {
            return item.getCapacity(stack);
        }

        @Override
        public boolean canExtract() {
            return item.getDischargeRate() > 0;
        }

        @Override
        public boolean canReceive() {
            return item.getChargeRate() > 0;
        }
    }
}
