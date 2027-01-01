package com.hbm.item.machine;

import com.hbm.HbmNuclearTech;
import com.hbm.recipe.ChemistryRecipe;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Tells a chemical plant which recipe to run. */
public final class ChemistryTemplateItem extends MachineTemplateItem<ChemistryRecipe> {
    public ChemistryTemplateItem(Properties properties) {
        super(properties, HbmDataComponents.CHEMISTRY_RECIPE, ChemistryRecipe.class);
    }

    public static ItemStack create(ResourceLocation recipe) {
        return HbmItems.CHEMISTRY_TEMPLATE.get().createFor(recipe);
    }

    @Nullable
    public static ChemistryRecipe getRecipe(ItemStack stack, RecipeManager recipes) {
        return HbmItems.CHEMISTRY_TEMPLATE.get().findRecipe(stack, recipes);
    }

    /** What the process is called; recipes of other packs have no name and use the fallback. */
    public static Component getProcessName(ResourceLocation recipe, String fallback) {
        return recipe.getNamespace().equals(HbmNuclearTech.MODID)
            ? Component.translatableWithFallback("chem." + getShortName(recipe).toUpperCase(Locale.ROOT), fallback)
            : Component.literal(fallback);
    }

    /** The last part of the recipe's path, which the process name and its icon go by. */
    public static String getShortName(ResourceLocation recipe) {
        return recipe.getPath().substring(recipe.getPath().lastIndexOf('/') + 1);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation recipe = getRecipeId(stack);
        return recipe == null
            ? super.getName(stack)
            : Component.empty().append(super.getName(stack)).append(" ").append(getProcessName(recipe, recipe.toString()));
    }

    @Override
    protected List<ItemStack> results(ChemistryRecipe recipe) {
        return recipe.results();
    }

    @Override
    protected List<FluidStack> fluidResults(ChemistryRecipe recipe) {
        return recipe.fluidResults();
    }

    @Override
    protected List<SizedIngredient> ingredients(ChemistryRecipe recipe) {
        return recipe.sizedIngredients();
    }

    @Override
    protected List<FluidStack> fluidIngredients(ChemistryRecipe recipe) {
        return recipe.fluidIngredients().stream().flatMap(sized -> Arrays.stream(sized.getFluids()).limit(1)).toList();
    }

    @Override
    protected int duration(ChemistryRecipe recipe) {
        return recipe.duration();
    }
}
