package com.hbm.item.machine;

import com.hbm.recipe.AssemblerRecipe;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tells an assembly machine which recipe to run. */
public final class AssemblyTemplateItem extends MachineTemplateItem<AssemblerRecipe> {
    public AssemblyTemplateItem(Properties properties) {
        super(properties, HbmDataComponents.ASSEMBLY_RECIPE, AssemblerRecipe.class);
    }

    public static ItemStack create(ResourceLocation recipe) {
        return HbmItems.ASSEMBLY_TEMPLATE.get().createFor(recipe);
    }

    @Nullable
    public static AssemblerRecipe getRecipe(ItemStack stack, RecipeManager recipes) {
        return HbmItems.ASSEMBLY_TEMPLATE.get().findRecipe(stack, recipes);
    }

    @Override
    protected List<ItemStack> results(AssemblerRecipe recipe) {
        return List.of(recipe.result());
    }

    @Override
    protected List<FluidStack> fluidResults(AssemblerRecipe recipe) {
        return List.of();
    }

    @Override
    protected List<SizedIngredient> ingredients(AssemblerRecipe recipe) {
        return recipe.sizedIngredients();
    }

    @Override
    protected List<FluidStack> fluidIngredients(AssemblerRecipe recipe) {
        return List.of();
    }

    @Override
    protected int duration(AssemblerRecipe recipe) {
        return recipe.duration();
    }
}
