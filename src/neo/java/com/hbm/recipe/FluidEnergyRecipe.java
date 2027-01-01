package com.hbm.recipe;

import com.hbm.api.fluid.HbmFluidTank;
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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Turns a fluid into another and takes or gives energy. Loaded from
 * {@code data/<namespace>/recipe/<heat_exchanging|heat_boiling|turbine>/*.json}.
 *
 * @param energy what the given amount gives off or needs: heat in TU, or HE if it drives a turbine
 */
public record FluidEnergyRecipe(Kind kind, SizedFluidIngredient fluid, FluidStack result, float energy) implements Recipe<FluidRecipeInput> {
    public enum Kind {
        /** The heat exchanging heater cools a fluid down. */
        HEAT_EXCHANGING("heat"),
        /** The boiler on a heater heats a fluid up. */
        HEAT_BOILING("heat"),
        /** Turbines let steam expand. */
        TURBINE("energy");

        private final String energyField;

        Kind(String energyField) {
            this.energyField = energyField;
        }

        public RecipeType<FluidEnergyRecipe> type() {
            return switch (this) {
                case HEAT_EXCHANGING -> HbmRecipeSerializers.HEAT_EXCHANGING_TYPE.get();
                case HEAT_BOILING -> HbmRecipeSerializers.HEAT_BOILING_TYPE.get();
                case TURBINE -> HbmRecipeSerializers.TURBINE_TYPE.get();
            };
        }

        private RecipeSerializer<FluidEnergyRecipe> serializer() {
            return switch (this) {
                case HEAT_EXCHANGING -> HbmRecipeSerializers.HEAT_EXCHANGING_SERIALIZER.get();
                case HEAT_BOILING -> HbmRecipeSerializers.HEAT_BOILING_SERIALIZER.get();
                case TURBINE -> HbmRecipeSerializers.TURBINE_SERIALIZER.get();
            };
        }

        /** The recipe for a kind of fluid, whatever its amount. */
        @Nullable
        public FluidEnergyRecipe find(@Nullable Level level, FluidStack fluid) {
            return level == null || fluid.isEmpty() ? null : level.getRecipeManager()
                .getRecipeFor(type(), new FluidRecipeInput(fluid), level)
                .map(RecipeHolder::value)
                .orElse(null);
        }
    }

    /** Runs the recipe as often as the fluid, the space and the limit allow, and returns how often that was. */
    public int run(HbmFluidTank input, HbmFluidTank output, int limit) {
        if (!output.isEmpty() && !FluidStack.isSameFluidSameComponents(output.getFluid(), result)) {
            return 0;
        }
        int runs = Math.min(limit, Math.min(input.getFluidAmount() / fluid.amount(), output.getSpace() / result.getAmount()));
        if (runs <= 0) {
            return 0;
        }
        input.drain(runs * fluid.amount(), IFluidHandler.FluidAction.EXECUTE);
        output.fill(result.copyWithAmount(runs * result.getAmount()), IFluidHandler.FluidAction.EXECUTE);
        return runs;
    }

    /** Empties the output tank if what is in it comes from another recipe. */
    public void flush(HbmFluidTank output) {
        if (!output.isEmpty() && !FluidStack.isSameFluidSameComponents(output.getFluid(), result)) {
            output.setFluid(FluidStack.EMPTY);
        }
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
        return kind.serializer();
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type();
    }

    public static final class Serializer implements RecipeSerializer<FluidEnergyRecipe> {
        private final MapCodec<FluidEnergyRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, FluidEnergyRecipe> streamCodec;

        public Serializer(Kind kind) {
            codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(FluidEnergyRecipe::fluid),
                FluidStack.CODEC.fieldOf("result").forGetter(FluidEnergyRecipe::result),
                ExtraCodecs.POSITIVE_FLOAT.fieldOf(kind.energyField).forGetter(FluidEnergyRecipe::energy)
            ).apply(instance, (fluid, result, energy) -> new FluidEnergyRecipe(kind, fluid, result, energy)));
            streamCodec = StreamCodec.composite(
                SizedFluidIngredient.STREAM_CODEC, FluidEnergyRecipe::fluid,
                FluidStack.STREAM_CODEC, FluidEnergyRecipe::result,
                ByteBufCodecs.FLOAT, FluidEnergyRecipe::energy,
                (fluid, result, energy) -> new FluidEnergyRecipe(kind, fluid, result, energy)
            );
        }

        @Override
        public MapCodec<FluidEnergyRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FluidEnergyRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
