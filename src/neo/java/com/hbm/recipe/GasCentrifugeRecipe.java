package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * Gas centrifuge recipe: each run uses up some fluid and makes one of up to four results, picked at random.
 * Loaded from {@code data/<namespace>/recipe/gas_centrifuging/*.json}.
 *
 * @param weights how likely each result is compared to the others; every result counts as 1 if this is empty
 * @param enriching whether the recipe is for machines with the enriching upgrade, which prefer it over the normal one
 */
public record GasCentrifugeRecipe(SizedFluidIngredient fluid, List<ItemStack> results, List<Integer> weights, boolean enriching)
    implements Recipe<GasCentrifugeRecipe.Input> {
    public static final int MAX_RESULTS = 4;

    public record Input(FluidStack fluid, boolean enriching) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return fluid.isEmpty();
        }
    }

    private int weight(int result) {
        return weights.isEmpty() ? 1 : weights.get(result);
    }

    /** Returns the index of the result this run makes. */
    public int pickResult(RandomSource random) {
        int total = 0;
        for (int i = 0; i < results.size(); i++) {
            total += weight(i);
        }
        int roll = random.nextInt(total);
        int picked = 0;
        while (roll >= weight(picked)) {
            roll -= weight(picked++);
        }
        return picked;
    }

    /** Looks at the kind of fluid only; the amount decides when the machine starts. */
    @Override
    public boolean matches(Input input, Level level) {
        return input.enriching() == enriching && fluid.ingredient().test(input.fluid());
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return results.getFirst().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return results.getFirst();
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.GAS_CENTRIFUGING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.GAS_CENTRIFUGING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<GasCentrifugeRecipe> {
        private static final MapCodec<GasCentrifugeRecipe> CODEC = RecordCodecBuilder.<GasCentrifugeRecipe>mapCodec(instance -> instance.group(
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(GasCentrifugeRecipe::fluid),
            ItemStack.STRICT_CODEC.listOf(1, MAX_RESULTS).fieldOf("results").forGetter(GasCentrifugeRecipe::results),
            Codec.intRange(1, 1_000_000).listOf(0, MAX_RESULTS).optionalFieldOf("weights", List.of()).forGetter(GasCentrifugeRecipe::weights),
            Codec.BOOL.optionalFieldOf("enriching", false).forGetter(GasCentrifugeRecipe::enriching)
        ).apply(instance, GasCentrifugeRecipe::new)).validate(recipe -> recipe.weights.isEmpty() || recipe.weights.size() == recipe.results.size()
            ? DataResult.success(recipe)
            : DataResult.error(() -> "A gas centrifuge recipe needs one weight for each result"));

        private static final StreamCodec<RegistryFriendlyByteBuf, GasCentrifugeRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedFluidIngredient.STREAM_CODEC, GasCentrifugeRecipe::fluid,
            ItemStack.LIST_STREAM_CODEC, GasCentrifugeRecipe::results,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(MAX_RESULTS)), GasCentrifugeRecipe::weights,
            ByteBufCodecs.BOOL, GasCentrifugeRecipe::enriching,
            GasCentrifugeRecipe::new
        );

        @Override
        public MapCodec<GasCentrifugeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GasCentrifugeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
