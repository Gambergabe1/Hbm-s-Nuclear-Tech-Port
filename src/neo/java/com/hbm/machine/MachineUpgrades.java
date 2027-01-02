package com.hbm.machine;

import com.hbm.registry.HbmItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/** Upgrades whose levels add up, as most machines use them. */
public enum MachineUpgrades {
    SPEED(List.of(HbmItems.UPGRADE_SPEED_1, HbmItems.UPGRADE_SPEED_2, HbmItems.UPGRADE_SPEED_3)) {
        @Override
        int levelOf(ItemStack stack) {
            return stack.is(HbmItems.UPGRADE_SCREM.get()) ? 6 : super.levelOf(stack);
        }
    },
    POWER(List.of(HbmItems.UPGRADE_POWER_1, HbmItems.UPGRADE_POWER_2, HbmItems.UPGRADE_POWER_3)),
    OVERDRIVE(List.of(HbmItems.UPGRADE_OVERDRIVE_1, HbmItems.UPGRADE_OVERDRIVE_2, HbmItems.UPGRADE_OVERDRIVE_3)),
    EFFECT(List.of(HbmItems.UPGRADE_EFFECT_1, HbmItems.UPGRADE_EFFECT_2, HbmItems.UPGRADE_EFFECT_3)),
    AFTERBURN(List.of(HbmItems.UPGRADE_AFTERBURN_1, HbmItems.UPGRADE_AFTERBURN_2, HbmItems.UPGRADE_AFTERBURN_3));

    private final List<? extends Supplier<Item>> tiers;

    MachineUpgrades(List<? extends Supplier<Item>> tiers) {
        this.tiers = tiers;
    }

    int levelOf(ItemStack stack) {
        for (int i = 0; i < tiers.size(); i++) {
            if (stack.is(tiers.get(i).get())) {
                return i + 1;
            }
        }
        return 0;
    }

    /** The levels of all given upgrades together, but no more than the machine can use. */
    public int level(List<ItemStack> upgrades, int max) {
        int level = 0;
        for (ItemStack stack : upgrades) {
            level += levelOf(stack);
        }
        return Math.min(level, max);
    }

    public boolean matches(ItemStack stack) {
        return levelOf(stack) > 0;
    }

    public static boolean isUpgrade(ItemStack stack) {
        return SPEED.matches(stack) || POWER.matches(stack) || OVERDRIVE.matches(stack);
    }
}
