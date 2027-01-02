package com.hbm.recipe;

import com.hbm.machine.Wavelength;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;

/**
 * SILEX recipe: an item that is dissolved in acid, or a fluid, becomes a solution, and a laser splits that up into one of
 * several results, picked at random. Loaded from {@code data/<namespace>/recipe/isotope_separating/*.json}.
 *
 * @param weights     how likely each result is compared to the others; every result counts as 1 if this is empty
 * @param solution    how much solution one item, or the given amount of the fluid, makes
 * @param consumption how much solution one result takes
 * @param laser       the weakest laser that does it; stronger ones are faster
 */
public record IsotopeSeparatingRecipe(
    Optional<Ingredient> ingredient, Optional<SizedFluidIngredient> fluid, List<ItemStack> results, List<Integer> weights,
    int solution, int consumption, Wavelength laser
) implements Recipe<IsotopeSeparatingRecipe.Input> {
    public static final int DEFAULT_SOLUTION = 900;
    public static final int DEFAULT_CONSUMPTION = 100;
    public static final int MAX_RESULTS = 9;

    /** Either an item or a fluid. */
    public record Input(ItemStack item, FluidStack fluid) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return item;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return item.isEmpty() && fluid.isEmpty();
        }
    }

    private int weight(int result) {
        return weights.isEmpty() ? 1 : weights.get(result);
    }

    public ItemStack pickResult(RandomSource random) {
        int total = 0;
        for (int i = 0; i < results.size(); i++) {
            total += weight(i);
        }
        int roll = random.nextInt(total);
        int picked = 0;
        while (roll >= weight(picked)) {
            roll -= weight(picked++);
        }
        return results.get(picked).copy();
    }

    /** Looks at the kind of fluid only. */
    @Override
    public boolean matches(Input input, Level level) {
        return input.item().isEmpty()
            ? fluid.isPresent() && fluid.get().ingredient().test(input.fluid())
            : ingredient.isPresent() && ingredient.get().test(input.item());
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
        return HbmRecipeSerializers.ISOTOPE_SEPARATING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.ISOTOPE_SEPARATING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<IsotopeSeparatingRecipe> {
        private static final MapCodec<IsotopeSeparatingRecipe> CODEC = RecordCodecBuilder.<IsotopeSeparatingRecipe>mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("ingredient").forGetter(IsotopeSeparatingRecipe::ingredient),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid").forGetter(IsotopeSeparatingRecipe::fluid),
            ItemStack.STRICT_CODEC.listOf(1, MAX_RESULTS).fieldOf("results").forGetter(IsotopeSeparatingRecipe::results),
            Codec.intRange(1, 1_000_000).listOf(0, MAX_RESULTS).optionalFieldOf("weights", List.of()).forGetter(IsotopeSeparatingRecipe::weights),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("solution", DEFAULT_SOLUTION).forGetter(IsotopeSeparatingRecipe::solution),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("consumption", DEFAULT_CONSUMPTION).forGetter(IsotopeSeparatingRecipe::consumption),
            Wavelength.CODEC.optionalFieldOf("laser", Wavelength.RADIO).forGetter(IsotopeSeparatingRecipe::laser)
        ).apply(instance, IsotopeSeparatingRecipe::new)).validate(Serializer::validate);

        private static final StreamCodec<RegistryFriendlyByteBuf, IsotopeSeparatingRecipe> STREAM_CODEC = new StreamCodec<>() {
            private final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> ingredients = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC);
            private final StreamCodec<RegistryFriendlyByteBuf, Optional<SizedFluidIngredient>> fluids = ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC);

            @Override
            public IsotopeSeparatingRecipe decode(RegistryFriendlyByteBuf buffer) {
                return new IsotopeSeparatingRecipe(
                    ingredients.decode(buffer), fluids.decode(buffer), ItemStack.LIST_STREAM_CODEC.decode(buffer),
                    buffer.readList(buf -> buf.readVarInt()), buffer.readVarInt(), buffer.readVarInt(), Wavelength.STREAM_CODEC.decode(buffer)
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, IsotopeSeparatingRecipe recipe) {
                ingredients.encode(buffer, recipe.ingredient);
                fluids.encode(buffer, recipe.fluid);
                ItemStack.LIST_STREAM_CODEC.encode(buffer, recipe.results);
                buffer.writeCollection(recipe.weights, (buf, weight) -> buf.writeVarInt(weight));
                buffer.writeVarInt(recipe.solution);
                buffer.writeVarInt(recipe.consumption);
                Wavelength.STREAM_CODEC.encode(buffer, recipe.laser);
            }
        };

        private static DataResult<IsotopeSeparatingRecipe> validate(IsotopeSeparatingRecipe recipe) {
            if (recipe.ingredient.isPresent() == recipe.fluid.isPresent()) {
                return DataResult.error(() -> "An isotope separating recipe needs either an ingredient or a fluid");
            }
            return recipe.weights.isEmpty() || recipe.weights.size() == recipe.results.size()
                ? DataResult.success(recipe)
                : DataResult.error(() -> "An isotope separating recipe needs one weight for each result");
        }

        @Override
        public MapCodec<IsotopeSeparatingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, IsotopeSeparatingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
