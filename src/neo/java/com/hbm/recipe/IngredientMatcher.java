package com.hbm.recipe;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Matches counted ingredients in any order against any number of slots. */
public final class IngredientMatcher {
    private IngredientMatcher() {
    }

    /** Returns how many items to take from each stack, or null if something is missing. */
    public static int @Nullable [] findConsumption(List<SizedIngredient> ingredients, List<ItemStack> stacks) {
        int[] taken = new int[stacks.size()];
        for (SizedIngredient sized : ingredients) {
            int missing = sized.count();
            for (int slot = 0; slot < taken.length && missing > 0; slot++) {
                ItemStack stack = stacks.get(slot);
                int available = stack.getCount() - taken[slot];
                if (available > 0 && sized.ingredient().test(stack)) {
                    int used = Math.min(available, missing);
                    taken[slot] += used;
                    missing -= used;
                }
            }
            if (missing > 0) {
                return null;
            }
        }
        return taken;
    }
}
