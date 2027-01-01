package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Heat exchanging heater recipe: cools a fluid down. Loaded from {@code data/<namespace>/recipe/heat_exchanging/*.json}.
 *
 * @param heat what the heater gets out of the given amount, in TU
 */
public record HeatExchangeRecipe(SizedFluidIngredient fluid, FluidStack result, float heat) implements Recipe<FluidRecipeInput> {
    /** The recipe for a kind of fluid, whatever its amount. */
    @Nullable
    public static HeatExchangeRecipe find(@Nullable Level level, FluidStack fluid) {
        return level == null || fluid.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.HEAT_EXCHANGING_TYPE.get(), new FluidRecipeInput(fluid), level)
            .map(RecipeHolder::value)
            .orElse(null);
    }

    @Override
    public boolean matches(FluidRecipeInput input, Level level) {
        return fluid.ingredient().test(input.fluid());
    }

    @Override
    public ItemStack assemble(FluidRecipeInput input, HolderLookup.Provider registries) {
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
        return HbmRecipeSerializers.HEAT_EXCHANGING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.HEAT_EXCHANGING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<HeatExchangeRecipe> {
        private static final MapCodec<HeatExchangeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(HeatExchangeRecipe::fluid),
            FluidStack.CODEC.fieldOf("result").forGetter(HeatExchangeRecipe::result),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("heat").forGetter(HeatExchangeRecipe::heat)
        ).apply(instance, HeatExchangeRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, HeatExchangeRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedFluidIngredient.STREAM_CODEC, HeatExchangeRecipe::fluid,
            FluidStack.STREAM_CODEC, HeatExchangeRecipe::result,
            ByteBufCodecs.FLOAT, HeatExchangeRecipe::heat,
            HeatExchangeRecipe::new
        );

        @Override
        public MapCodec<HeatExchangeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, HeatExchangeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
