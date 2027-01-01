package com.hbm.recipe;

import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.item.rbmk.RBMKPelletItem;
import com.hbm.rbmk.RBMKFuelState;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Takes the pellets out of a used fuel rod that has cooled below 50 °C. The empty rod is the crafting remainder. */
public class RBMKPelletRecipe extends CustomRecipe {
    private static final double MAX_HANDLING_TEMPERATURE = 50.0D;

    public RBMKPelletRecipe(CraftingBookCategory category) {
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
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof RBMKFuelRodItem rod) {
                RBMKFuelState state = rod.state(stack);
                boolean cool = state.hullHeat() < MAX_HANDLING_TEMPERATURE && state.coreHeat() < MAX_HANDLING_TEMPERATURE;
                return cool && rod.fuel().enrichment(state) <= 0.99D ? RBMKPelletItem.fromRod(rod, stack) : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.RBMK_PELLET_SERIALIZER.get();
    }
}
