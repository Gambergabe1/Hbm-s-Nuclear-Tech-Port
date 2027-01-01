package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;

/**
 * Industrial mixer recipe: up to two fluids and one kind of item make a fluid. The player selects it on the machine.
 * Loaded from {@code data/<namespace>/recipe/mixing/*.json}.
 *
 * @param duration ticks without upgrades
 */
public record MixingRecipe(
    List<SizedFluidIngredient> fluidIngredients,
    Optional<SizedIngredient> ingredient,
    FluidStack result,
    int duration
) implements Recipe<SingleRecipeInput> {
    public static final int MAX_FLUIDS = 2;
    public static final int DEFAULT_DURATION = 100;

    /** The mixer also checks its tanks, which this cannot see. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.map(needed -> needed.test(input.item())).orElse(true);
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
        return HbmRecipeSerializers.MIXING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.MIXING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<MixingRecipe> {
        private static final MapCodec<MixingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedFluidIngredient.FLAT_CODEC.listOf(0, MAX_FLUIDS).optionalFieldOf("fluid_ingredients", List.of()).forGetter(MixingRecipe::fluidIngredients),
            SizedIngredient.FLAT_CODEC.optionalFieldOf("ingredient").forGetter(MixingRecipe::ingredient),
            FluidStack.CODEC.fieldOf("result").forGetter(MixingRecipe::result),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(MixingRecipe::duration)
        ).apply(instance, MixingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, MixingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FLUIDS)), MixingRecipe::fluidIngredients,
            ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC), MixingRecipe::ingredient,
            FluidStack.STREAM_CODEC, MixingRecipe::result,
            ByteBufCodecs.VAR_INT, MixingRecipe::duration,
            MixingRecipe::new
        );

        @Override
        public MapCodec<MixingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MixingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
