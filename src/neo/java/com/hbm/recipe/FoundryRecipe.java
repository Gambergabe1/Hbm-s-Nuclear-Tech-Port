package com.hbm.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/** What the recipes of the foundry have in common. {@link FoundryRecipes} finds them. */
public interface FoundryRecipe extends Recipe<SingleRecipeInput> {
    @Override
    default ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return getResultItem(registries).copy();
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    default ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    default boolean isSpecial() {
        return true;
    }
}
