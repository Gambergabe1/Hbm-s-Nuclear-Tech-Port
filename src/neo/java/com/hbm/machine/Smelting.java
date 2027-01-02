package com.hbm.machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** What furnaces make of an item, whatever heats them. */
public final class Smelting {
    private Smelting() {
    }

    /** Empty if the item cannot be smelted. */
    public static ItemStack result(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
            .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    public static boolean canSmelt(Level level, ItemStack stack) {
        return !result(level, stack).isEmpty();
    }
}
