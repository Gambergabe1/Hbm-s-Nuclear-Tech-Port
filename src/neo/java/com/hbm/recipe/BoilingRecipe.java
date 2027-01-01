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
 * Boiler recipe: heats a fluid up. Loaded from {@code data/<namespace>/recipe/boiling/*.json}.
 *
 * @param temperature how hot the boiler has to be, in °C; it works once more for every multiple of this
 * @param power what an electric boiler uses per tick, in HE
 */
public record BoilingRecipe(SizedFluidIngredient fluid, FluidStack result, int temperature, int power) implements Recipe<FluidRecipeInput> {
    private static final int DEFAULT_POWER = 400;

    /** The recipe for a kind of fluid, whatever its amount. */
    @Nullable
    public static BoilingRecipe find(@Nullable Level level, FluidStack fluid) {
        return level == null || fluid.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.BOILING_TYPE.get(), new FluidRecipeInput(fluid), level)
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
        return HbmRecipeSerializers.BOILING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.BOILING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<BoilingRecipe> {
        private static final MapCodec<BoilingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(BoilingRecipe::fluid),
            FluidStack.CODEC.fieldOf("result").forGetter(BoilingRecipe::result),
            ExtraCodecs.POSITIVE_INT.fieldOf("temperature").forGetter(BoilingRecipe::temperature),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("power", DEFAULT_POWER).forGetter(BoilingRecipe::power)
        ).apply(instance, BoilingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, BoilingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedFluidIngredient.STREAM_CODEC, BoilingRecipe::fluid,
            FluidStack.STREAM_CODEC, BoilingRecipe::result,
            ByteBufCodecs.VAR_INT, BoilingRecipe::temperature,
            ByteBufCodecs.VAR_INT, BoilingRecipe::power,
            BoilingRecipe::new
        );

        @Override
        public MapCodec<BoilingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BoilingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
