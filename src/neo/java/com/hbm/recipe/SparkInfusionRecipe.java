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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * What the beam of a dark fusion emitter does to the contents of a tungsten crate.
 * Loaded from {@code data/<namespace>/recipe/spark_infusion/*.json}.
 *
 * @param sparks how strong the beam has to be. With exactly as much, one item takes 1,000 ticks on average.
 */
public record SparkInfusionRecipe(Ingredient ingredient, ItemStack result, long sparks) implements Recipe<SingleRecipeInput> {
    /** A beam that is a little too weak still works. */
    private static final double TOLERANCE = 0.9D;
    private static final double CHANCE = 0.001D;

    @Nullable
    public static SparkInfusionRecipe find(@Nullable Level level, ItemStack stack) {
        return level == null || stack.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.SPARK_INFUSION_TYPE.get(), new SingleRecipeInput(stack), level)
            .map(RecipeHolder::value).orElse(null);
    }

    /** Whether a whole stack changes this tick. Large ones take longer, strong beams are faster. */
    public boolean happens(long beam, int count, RandomSource random) {
        return beam > sparks * TOLERANCE && count * random.nextDouble() * sparks / beam < CHANCE;
    }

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
        return HbmRecipeSerializers.SPARK_INFUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.SPARK_INFUSION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<SparkInfusionRecipe> {
        private static final MapCodec<SparkInfusionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SparkInfusionRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SparkInfusionRecipe::result),
            Codec.LONG.validate(Serializer::positive).fieldOf("sparks").forGetter(SparkInfusionRecipe::sparks)
        ).apply(instance, SparkInfusionRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, SparkInfusionRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SparkInfusionRecipe::ingredient,
            ItemStack.STREAM_CODEC, SparkInfusionRecipe::result,
            ByteBufCodecs.VAR_LONG, SparkInfusionRecipe::sparks,
            SparkInfusionRecipe::new
        );

        private static DataResult<Long> positive(long value) {
            return value > 0L ? DataResult.success(value) : DataResult.error(() -> "Value must be positive: " + value);
        }

        @Override
        public MapCodec<SparkInfusionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SparkInfusionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
