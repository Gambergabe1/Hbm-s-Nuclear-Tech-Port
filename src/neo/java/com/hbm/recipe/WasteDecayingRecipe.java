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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Nuclear waste disposal drum recipe. Loaded from {@code data/<namespace>/recipe/waste_decaying/*.json}.
 *
 * @param duration how many ticks it takes on average
 * @param liquid   how many millibuckets of liquid waste come out
 * @param gas      how many millibuckets of gaseous waste come out
 */
public record WasteDecayingRecipe(Ingredient ingredient, ItemStack result, int duration, int liquid, int gas) implements Recipe<SingleRecipeInput> {
    /** How long one item takes on average, in ticks. */
    public static final int DEFAULT_DURATION = 18_000;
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
        return HbmRecipeSerializers.WASTE_DECAYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.WASTE_DECAYING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<WasteDecayingRecipe> {
        private static final MapCodec<WasteDecayingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(WasteDecayingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(WasteDecayingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", DEFAULT_DURATION).forGetter(WasteDecayingRecipe::duration),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("liquid", 0).forGetter(WasteDecayingRecipe::liquid),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("gas", 0).forGetter(WasteDecayingRecipe::gas)
        ).apply(instance, WasteDecayingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, WasteDecayingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, WasteDecayingRecipe::ingredient,
            ItemStack.STREAM_CODEC, WasteDecayingRecipe::result,
            ByteBufCodecs.VAR_INT, WasteDecayingRecipe::duration,
            ByteBufCodecs.VAR_INT, WasteDecayingRecipe::liquid,
            ByteBufCodecs.VAR_INT, WasteDecayingRecipe::gas,
            WasteDecayingRecipe::new
        );

        @Override
        public MapCodec<WasteDecayingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, WasteDecayingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
