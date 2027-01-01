package com.hbm.recipe;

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
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Makes an item out of a fluid: solidifier and coker. Loaded from {@code data/<namespace>/recipe/<solidifying|coking>/*.json}.
 *
 * @param byproduct a fluid that the coker makes on the side
 */
public record FluidToItemRecipe(Kind kind, SizedFluidIngredient fluid, ItemStack result, Optional<FluidStack> byproduct) implements Recipe<FluidRecipeInput> {
    public enum Kind {
        SOLIDIFYING,
        COKING;

        public RecipeType<FluidToItemRecipe> type() {
            return switch (this) {
                case SOLIDIFYING -> HbmRecipeSerializers.SOLIDIFYING_TYPE.get();
                case COKING -> HbmRecipeSerializers.COKING_TYPE.get();
            };
        }

        private RecipeSerializer<FluidToItemRecipe> serializer() {
            return switch (this) {
                case SOLIDIFYING -> HbmRecipeSerializers.SOLIDIFYING_SERIALIZER.get();
                case COKING -> HbmRecipeSerializers.COKING_SERIALIZER.get();
            };
        }

        /** The recipe for a kind of fluid, whatever its amount. */
        @Nullable
        public FluidToItemRecipe find(@Nullable Level level, FluidStack fluid) {
            return level == null || fluid.isEmpty() ? null : level.getRecipeManager()
                .getRecipeFor(type(), new FluidRecipeInput(fluid), level)
                .map(RecipeHolder::value)
                .orElse(null);
        }
    }

    @Override
    public boolean matches(FluidRecipeInput input, Level level) {
        return fluid.ingredient().test(input.fluid());
    }

    @Override
    public ItemStack assemble(FluidRecipeInput input, HolderLookup.Provider registries) {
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
        return kind.serializer();
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type();
    }

    public static final class Serializer implements RecipeSerializer<FluidToItemRecipe> {
        private final MapCodec<FluidToItemRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, FluidToItemRecipe> streamCodec;

        public Serializer(Kind kind) {
            MapCodec<SizedFluidIngredient> fluid = SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid");
            MapCodec<ItemStack> result = ItemStack.STRICT_CODEC.fieldOf("result");
            codec = switch (kind) {
                case SOLIDIFYING -> RecordCodecBuilder.mapCodec(instance -> instance.group(
                    fluid.forGetter(FluidToItemRecipe::fluid),
                    result.forGetter(FluidToItemRecipe::result)
                ).apply(instance, (input, product) -> new FluidToItemRecipe(kind, input, product, Optional.empty())));
                case COKING -> RecordCodecBuilder.mapCodec(instance -> instance.group(
                    fluid.forGetter(FluidToItemRecipe::fluid),
                    result.forGetter(FluidToItemRecipe::result),
                    FluidStack.CODEC.optionalFieldOf("byproduct").forGetter(FluidToItemRecipe::byproduct)
                ).apply(instance, (input, product, byproduct) -> new FluidToItemRecipe(kind, input, product, byproduct)));
            };
            streamCodec = StreamCodec.composite(
                SizedFluidIngredient.STREAM_CODEC, FluidToItemRecipe::fluid,
                ItemStack.STREAM_CODEC, FluidToItemRecipe::result,
                ByteBufCodecs.optional(FluidStack.STREAM_CODEC), FluidToItemRecipe::byproduct,
                (input, product, byproduct) -> new FluidToItemRecipe(kind, input, product, byproduct)
            );
        }

        @Override
        public MapCodec<FluidToItemRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FluidToItemRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
