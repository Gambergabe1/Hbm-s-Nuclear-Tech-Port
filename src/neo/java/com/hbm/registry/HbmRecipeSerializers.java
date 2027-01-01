package com.hbm.registry;

import com.hbm.recipe.AlloyRecipe;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.HbmNuclearTech;
import com.hbm.recipe.PressRecipe;
import com.hbm.recipe.RBMKPelletRecipe;
import com.hbm.recipe.ShredderRecipe;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmRecipeSerializers {
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, HbmNuclearTech.MODID);
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, HbmNuclearTech.MODID);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ShredderRecipe>> SHREDDER_TYPE =
        RECIPE_TYPES.register("shredding", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "shredding")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ShredderRecipe.Serializer> SHREDDER_SERIALIZER =
        RECIPE_SERIALIZERS.register("shredding", ShredderRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<PressRecipe>> PRESSING_TYPE =
        RECIPE_TYPES.register("pressing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "pressing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, PressRecipe.Serializer> PRESSING_SERIALIZER =
        RECIPE_SERIALIZERS.register("pressing", PressRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AlloyRecipe>> ALLOYING_TYPE =
        RECIPE_TYPES.register("alloying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "alloying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AlloyRecipe.Serializer> ALLOYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("alloying", AlloyRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AssemblerRecipe>> ASSEMBLING_TYPE =
        RECIPE_TYPES.register("assembling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "assembling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AssemblerRecipe.Serializer> ASSEMBLING_SERIALIZER =
        RECIPE_SERIALIZERS.register("assembling", AssemblerRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<RBMKPelletRecipe>> RBMK_PELLET_SERIALIZER =
        RECIPE_SERIALIZERS.register("rbmk_pellets", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(RBMKPelletRecipe::new));

    private HbmRecipeSerializers() {
    }

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
