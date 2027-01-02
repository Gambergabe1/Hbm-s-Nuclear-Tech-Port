package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Combination oven recipe: heat turns an item into another one and sets a fluid free. One of the two may be missing.
 * Loaded from {@code data/<namespace>/recipe/combination/*.json}.
 */
public record CombinationRecipe(Ingredient ingredient, Optional<ItemStack> result, Optional<FluidStack> byproduct) implements Recipe<SingleRecipeInput> {
    @Nullable
    public static CombinationRecipe find(@Nullable Level level, ItemStack stack) {
        return level == null || stack.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.COMBINATION_TYPE.get(), new SingleRecipeInput(stack), level)
            .map(RecipeHolder::value).orElse(null);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result.orElse(ItemStack.EMPTY);
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.COMBINATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.COMBINATION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CombinationRecipe> {
        private static final MapCodec<CombinationRecipe> CODEC = RecordCodecBuilder.<CombinationRecipe>mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CombinationRecipe::ingredient),
            ItemStack.CODEC.optionalFieldOf("result").forGetter(CombinationRecipe::result),
            FluidStack.CODEC.optionalFieldOf("byproduct").forGetter(CombinationRecipe::byproduct)
        ).apply(instance, CombinationRecipe::new)).validate(recipe -> recipe.result.isEmpty() && recipe.byproduct.isEmpty()
            ? DataResult.error(() -> "Combination recipe needs a result or a byproduct") : DataResult.success(recipe));

        private static final StreamCodec<RegistryFriendlyByteBuf, CombinationRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CombinationRecipe::ingredient,
            ByteBufCodecs.optional(ItemStack.STREAM_CODEC), CombinationRecipe::result,
            ByteBufCodecs.optional(FluidStack.STREAM_CODEC), CombinationRecipe::byproduct,
            CombinationRecipe::new
        );

        @Override
        public MapCodec<CombinationRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CombinationRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
