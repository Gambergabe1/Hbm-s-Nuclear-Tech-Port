package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Optional;

/**
 * RBMK irradiation channel recipe. Loaded from {@code data/<namespace>/recipe/outgassing/*.json}.
 *
 * @param flux        how much flux one item has to absorb
 * @param result      empty if nothing is left of the item
 * @param fluidResult the gas that the item gives off, if any
 */
public record OutgassingRecipe(Ingredient ingredient, int flux, ItemStack result, Optional<FluidStack> fluidResult) implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_FLUX = 1_000;
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.OUTGASSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.OUTGASSING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<OutgassingRecipe> {
        private static final MapCodec<OutgassingRecipe> CODEC = RecordCodecBuilder.<OutgassingRecipe>mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(OutgassingRecipe::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("flux", DEFAULT_FLUX).forGetter(OutgassingRecipe::flux),
            ItemStack.STRICT_CODEC.optionalFieldOf("result", ItemStack.EMPTY).forGetter(OutgassingRecipe::result),
            FluidStack.CODEC.optionalFieldOf("fluid_result").forGetter(OutgassingRecipe::fluidResult)
        ).apply(instance, OutgassingRecipe::new)).validate(recipe -> recipe.result.isEmpty() && recipe.fluidResult.isEmpty()
            ? DataResult.error(() -> "An outgassing recipe needs a result or a fluid result")
            : DataResult.success(recipe));

        private static final StreamCodec<RegistryFriendlyByteBuf, OutgassingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, OutgassingRecipe::ingredient,
            ByteBufCodecs.VAR_INT, OutgassingRecipe::flux,
            ItemStack.OPTIONAL_STREAM_CODEC, OutgassingRecipe::result,
            ByteBufCodecs.optional(FluidStack.STREAM_CODEC), OutgassingRecipe::fluidResult,
            OutgassingRecipe::new
        );

        @Override
        public MapCodec<OutgassingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, OutgassingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
