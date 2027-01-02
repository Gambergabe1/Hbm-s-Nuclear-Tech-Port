package com.hbm.recipe;

import com.hbm.reactor.FuelRod;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Takes the fuel out of a rod that no reactor has burned yet. */
public class UnloadRodRecipe extends CustomRecipe {
    public UnloadRodRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return assemble(input);
    }

    private static ItemStack assemble(CraftingInput input) {
        if (input.ingredientCount() != 1) {
            return ItemStack.EMPTY;
        }
        return input.items().stream()
            .filter(stack -> FuelRod.of(stack) != null && FuelRod.used(stack) == 0)
            .findFirst()
            .map(stack -> FuelRod.of(stack).contents().copy())
            .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.UNLOAD_ROD_SERIALIZER.get();
    }
}
