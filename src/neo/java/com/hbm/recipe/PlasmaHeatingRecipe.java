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
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Plasma heater recipe: two fuels become a plasma. Loaded from {@code data/<namespace>/recipe/plasma_heating/*.json}.
 *
 * @param power HE for the given amounts; the heater runs the recipe many times a tick
 */
public record PlasmaHeatingRecipe(List<SizedFluidIngredient> fuels, FluidStack result, int power) implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_POWER = 100_000;
    private static final int FUELS = 2;

    private static Stream<PlasmaHeatingRecipe> all(@Nullable Level level) {
        return level == null ? Stream.empty()
            : level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.PLASMA_HEATING_TYPE.get()).stream().map(RecipeHolder::value);
    }

    /** The recipe that two fuels are for, whichever comes first, or null. */
    @Nullable
    public static PlasmaHeatingRecipe find(@Nullable Level level, FluidStack first, FluidStack second) {
        return all(level).filter(recipe -> recipe.pairs(first, second)).findFirst().orElse(null);
    }

    /** Whether a fuel is good for anything next to another one, which may be empty. */
    public static boolean isFuel(@Nullable Level level, FluidStack fuel, FluidStack other) {
        return all(level).anyMatch(recipe -> other.isEmpty()
            ? recipe.fuels.stream().anyMatch(needed -> needed.ingredient().test(fuel))
            : recipe.pairs(fuel, other));
    }

    private boolean pairs(FluidStack first, FluidStack second) {
        return amount(first, second) > 0 && amount(second, first) > 0;
    }

    /** How much of a fuel the recipe takes when it is paired with another one, or 0. */
    public int amount(FluidStack fuel, FluidStack other) {
        for (int i = 0; i < FUELS; i++) {
            if (fuels.get(i).ingredient().test(fuel) && fuels.get(1 - i).ingredient().test(other)) {
                return fuels.get(i).amount();
            }
        }
        return 0;
    }

    /** The heater compares its tanks, which this cannot see. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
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
        return HbmRecipeSerializers.PLASMA_HEATING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.PLASMA_HEATING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<PlasmaHeatingRecipe> {
        private static final MapCodec<PlasmaHeatingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedFluidIngredient.FLAT_CODEC.listOf(FUELS, FUELS).fieldOf("fuels").forGetter(PlasmaHeatingRecipe::fuels),
            FluidStack.CODEC.fieldOf("result").forGetter(PlasmaHeatingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("power", DEFAULT_POWER).forGetter(PlasmaHeatingRecipe::power)
        ).apply(instance, PlasmaHeatingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, PlasmaHeatingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(FUELS)), PlasmaHeatingRecipe::fuels,
            FluidStack.STREAM_CODEC, PlasmaHeatingRecipe::result,
            ByteBufCodecs.VAR_INT, PlasmaHeatingRecipe::power,
            PlasmaHeatingRecipe::new
        );

        @Override
        public MapCodec<PlasmaHeatingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PlasmaHeatingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
