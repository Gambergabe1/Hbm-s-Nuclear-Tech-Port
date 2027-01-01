package com.hbm.machine;

import com.hbm.HbmNuclearTech;
import com.hbm.recipe.PressRecipe;
import com.hbm.registry.HbmRecipeSerializers;
import com.hbm.registry.HbmTags;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.stream.Stream;

public final class PressRecipeRegistry {
    private PressRecipeRegistry() {
    }

    public static boolean isStamp(ItemStack stack) {
        return HbmTags.itemMatches(stack, HbmTags.pressStamps());
    }

    public static boolean hasAnyRecipeFor(Level level, ItemStack input) {
        return recipesFor(level, input).findAny().isPresent();
    }

    public static ItemStack getResult(Level level, ItemStack input, ItemStack stamp) {
        if (stamp.isEmpty() || !isStamp(stamp)) {
            return ItemStack.EMPTY;
        }
        return recipesFor(level, input)
            .filter(recipe -> recipe.acceptsStamp(stamp))
            .findFirst()
            .map(recipe -> recipe.result().copy())
            .orElse(ItemStack.EMPTY);
    }

    private static Stream<PressRecipe> recipesFor(Level level, ItemStack input) {
        if (level == null || input.isEmpty()) {
            return Stream.empty();
        }
        return level.getRecipeManager()
            .getAllRecipesFor(HbmRecipeSerializers.PRESSING_TYPE.get())
            .stream()
            .map(RecipeHolder::value)
            .filter(recipe -> recipe.ingredient().test(input));
    }

    /** All stamps that are made from a flat one, in the order they were registered. */
    public static List<Item> getShapedStamps() {
        return BuiltInRegistries.ITEM.stream().filter(item -> getBlankStamp(item) != Items.AIR).toList();
    }

    /** The flat stamp a shaped stamp is made from, or air if the item is no shaped stamp. */
    public static Item getBlankStamp(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        String path = id.getPath();
        if (!id.getNamespace().equals(HbmNuclearTech.MODID) || !path.startsWith("stamp_") || path.endsWith("_flat")) {
            return Items.AIR;
        }
        int shape = path.lastIndexOf('_');
        // The plain bullet stamps, such as stamp_357, are made of iron.
        String material = shape > "stamp".length() ? path.substring(0, shape) : "stamp_iron";
        return BuiltInRegistries.ITEM.get(id.withPath(material + "_flat"));
    }
}
