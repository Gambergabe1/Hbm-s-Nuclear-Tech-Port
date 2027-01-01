package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/** Liquefactor recipe: an item becomes a fluid. Loaded from {@code data/<namespace>/recipe/liquefying/*.json}. */
public record LiquefyingRecipe(Ingredient ingredient, FluidStack result) implements Recipe<SingleRecipeInput> {
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.LIQUEFYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.LIQUEFYING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<LiquefyingRecipe> {
        private static final MapCodec<LiquefyingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(LiquefyingRecipe::ingredient),
            FluidStack.CODEC.fieldOf("result").forGetter(LiquefyingRecipe::result)
        ).apply(instance, LiquefyingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, LiquefyingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, LiquefyingRecipe::ingredient,
            FluidStack.STREAM_CODEC, LiquefyingRecipe::result,
            LiquefyingRecipe::new
        );

        @Override
        public MapCodec<LiquefyingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LiquefyingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
