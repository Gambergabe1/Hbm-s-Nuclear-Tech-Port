package com.hbm.recipe;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.item.ScrapsItem;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

/** Finds the recipes of the foundry by item. There are hundreds, and crucibles ask for them every tick. */
public final class FoundryRecipes {
    private static final Map<RecipeManager, FoundryRecipes> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private final Map<Item, List<CrucibleSmeltingRecipe>> smelting;
    private final Map<Item, List<CastingRecipe>> casting;

    private FoundryRecipes(RecipeManager recipes) {
        smelting = byItem(recipes.getAllRecipesFor(HbmRecipeSerializers.CRUCIBLE_SMELTING_TYPE.get()), CrucibleSmeltingRecipe::ingredient);
        casting = byItem(recipes.getAllRecipesFor(HbmRecipeSerializers.CASTING_TYPE.get()), CastingRecipe::mold);
    }

    /** Of several recipes for an item, those that take the fewest other items come first: an item beats its tag. */
    private static <R extends Recipe<?>> Map<Item, List<R>> byItem(Collection<RecipeHolder<R>> recipes, Function<R, Ingredient> ingredient) {
        Map<Item, List<R>> result = new HashMap<>();
        recipes.stream().map(RecipeHolder::value)
            .sorted(Comparator.comparingInt(recipe -> ingredient.apply(recipe).getItems().length))
            .forEach(recipe -> Arrays.stream(ingredient.apply(recipe).getItems()).map(ItemStack::getItem).distinct()
                .forEach(item -> result.computeIfAbsent(item, key -> new ArrayList<>()).add(recipe)));
        return result;
    }

    private static FoundryRecipes of(Level level) {
        return CACHE.computeIfAbsent(level.getRecipeManager(), FoundryRecipes::new);
    }

    /** For clients, whose recipe manager stays when the recipes change. */
    public static void forget(RecipeManager recipes) {
        CACHE.remove(recipes);
    }

    /** What one of the given items melts into; nothing if it does not. */
    public static List<Metal> smelt(Level level, ItemStack stack) {
        Metal scraps = ScrapsItem.contents(stack);
        if (scraps != null) {
            return List.of(scraps);
        }
        for (CrucibleSmeltingRecipe recipe : of(level).smelting.getOrDefault(stack.getItem(), List.of())) {
            if (recipe.ingredient().test(stack)) {
                return recipe.results();
            }
        }
        return List.of();
    }

    /** What comes out of a mold; empty if the material does not go in there. */
    public static ItemStack cast(Level level, ItemStack mold, Holder<FoundryMaterial> material) {
        for (CastingRecipe recipe : of(level).casting.getOrDefault(mold.getItem(), List.of())) {
            if (recipe.material().equals(material) && recipe.mold().test(mold)) {
                return recipe.result();
            }
        }
        return ItemStack.EMPTY;
    }
}
