package com.hbm.recipe;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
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

import java.util.List;
import java.util.Optional;

/**
 * Splits a fluid into others: refinery, vacuum refinery, catalytic reformer, hydrotreater, catalytic cracking tower and
 * fractioning tower. Loaded from {@code data/<namespace>/recipe/<kind>/*.json}.
 *
 * @param additive  a second fluid that the hydrotreater needs
 * @param byproduct what the refinery makes on the side, once every 50 runs
 */
public record FluidProcessRecipe(Kind kind, SizedFluidIngredient fluid, Optional<SizedFluidIngredient> additive, List<FluidStack> results, ItemStack byproduct) implements Recipe<FluidRecipeInput> {
    public enum Kind {
        REFINING(4),
        VACUUM_DISTILLING(4),
        REFORMING(3),
        HYDROTREATING(2),
        CRACKING(2),
        FRACTIONING(2);

        public final int maxResults;

        Kind(int maxResults) {
            this.maxResults = maxResults;
        }

        public RecipeType<FluidProcessRecipe> type() {
            return switch (this) {
                case REFINING -> HbmRecipeSerializers.REFINING_TYPE.get();
                case VACUUM_DISTILLING -> HbmRecipeSerializers.VACUUM_DISTILLING_TYPE.get();
                case REFORMING -> HbmRecipeSerializers.REFORMING_TYPE.get();
                case HYDROTREATING -> HbmRecipeSerializers.HYDROTREATING_TYPE.get();
                case CRACKING -> HbmRecipeSerializers.CRACKING_TYPE.get();
                case FRACTIONING -> HbmRecipeSerializers.FRACTIONING_TYPE.get();
            };
        }

        private RecipeSerializer<FluidProcessRecipe> serializer() {
            return switch (this) {
                case REFINING -> HbmRecipeSerializers.REFINING_SERIALIZER.get();
                case VACUUM_DISTILLING -> HbmRecipeSerializers.VACUUM_DISTILLING_SERIALIZER.get();
                case REFORMING -> HbmRecipeSerializers.REFORMING_SERIALIZER.get();
                case HYDROTREATING -> HbmRecipeSerializers.HYDROTREATING_SERIALIZER.get();
                case CRACKING -> HbmRecipeSerializers.CRACKING_SERIALIZER.get();
                case FRACTIONING -> HbmRecipeSerializers.FRACTIONING_SERIALIZER.get();
            };
        }

        /** The recipe for a kind of fluid, whatever its amount. */
        @Nullable
        public FluidProcessRecipe find(@Nullable Level level, FluidStack fluid) {
            return level == null || fluid.isEmpty() ? null : level.getRecipeManager()
                .getRecipeFor(type(), new FluidRecipeInput(fluid), level)
                .map(RecipeHolder::value)
                .orElse(null);
        }

        /** Whether any recipe takes this as its second fluid. */
        public boolean usesAdditive(@Nullable Level level, FluidStack fluid) {
            return level != null && level.getRecipeManager().getAllRecipesFor(type()).stream()
                .anyMatch(holder -> holder.value().additive().filter(needed -> needed.ingredient().test(fluid)).isPresent());
        }
    }

    /** Whether the results have space. A tank with something else in it counts as empty, as {@link #run} flushes it. */
    public boolean fits(List<HbmFluidTank> outputs) {
        for (int i = 0; i < results.size(); i++) {
            HbmFluidTank tank = outputs.get(i);
            int stored = holdsResult(tank, i) ? tank.getFluidAmount() : 0;
            if (stored + results.get(i).getAmount() > tank.getCapacity()) {
                return false;
            }
        }
        return true;
    }

    public void run(HbmFluidTank input, List<HbmFluidTank> outputs) {
        input.drain(fluid.amount(), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < results.size(); i++) {
            HbmFluidTank tank = outputs.get(i);
            int stored = holdsResult(tank, i) ? tank.getFluidAmount() : 0;
            tank.setFluid(results.get(i).copyWithAmount(stored + results.get(i).getAmount()));
        }
    }

    private boolean holdsResult(HbmFluidTank tank, int result) {
        return FluidStack.isSameFluidSameComponents(tank.getFluid(), results.get(result));
    }

    @Override
    public boolean matches(FluidRecipeInput input, Level level) {
        return fluid.ingredient().test(input.fluid());
    }

    @Override
    public ItemStack assemble(FluidRecipeInput input, HolderLookup.Provider registries) {
        return byproduct.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return byproduct;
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

    public static final class Serializer implements RecipeSerializer<FluidProcessRecipe> {
        private final MapCodec<FluidProcessRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, FluidProcessRecipe> streamCodec;

        public Serializer(Kind kind) {
            MapCodec<List<FluidStack>> results = FluidStack.CODEC.listOf(1, kind.maxResults).fieldOf("results");
            MapCodec<SizedFluidIngredient> fluid = SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid");
            codec = switch (kind) {
                case REFINING -> RecordCodecBuilder.mapCodec(instance -> instance.group(
                    fluid.forGetter(FluidProcessRecipe::fluid),
                    results.forGetter(FluidProcessRecipe::results),
                    ItemStack.STRICT_CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY).forGetter(FluidProcessRecipe::byproduct)
                ).apply(instance, (input, products, byproduct) -> new FluidProcessRecipe(kind, input, Optional.empty(), products, byproduct)));
                case HYDROTREATING -> RecordCodecBuilder.mapCodec(instance -> instance.group(
                    fluid.forGetter(FluidProcessRecipe::fluid),
                    SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("additive").forGetter(FluidProcessRecipe::additive),
                    results.forGetter(FluidProcessRecipe::results)
                ).apply(instance, (input, additive, products) -> new FluidProcessRecipe(kind, input, additive, products, ItemStack.EMPTY)));
                default -> RecordCodecBuilder.mapCodec(instance -> instance.group(
                    fluid.forGetter(FluidProcessRecipe::fluid),
                    results.forGetter(FluidProcessRecipe::results)
                ).apply(instance, (input, products) -> new FluidProcessRecipe(kind, input, Optional.empty(), products, ItemStack.EMPTY)));
            };
            streamCodec = StreamCodec.composite(
                SizedFluidIngredient.STREAM_CODEC, FluidProcessRecipe::fluid,
                ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), FluidProcessRecipe::additive,
                FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list(kind.maxResults)), FluidProcessRecipe::results,
                ItemStack.OPTIONAL_STREAM_CODEC, FluidProcessRecipe::byproduct,
                (input, additive, products, byproduct) -> new FluidProcessRecipe(kind, input, additive, products, byproduct)
            );
        }

        @Override
        public MapCodec<FluidProcessRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FluidProcessRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
