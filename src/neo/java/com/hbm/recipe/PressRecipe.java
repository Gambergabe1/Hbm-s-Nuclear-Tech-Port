package com.hbm.recipe;

import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * Data-driven press recipe: one item in, one item out. The
 * stamp is worn but not consumed, so it is no part of the recipe match; the
 * optional {@code stamp} says which stamps make this recipe, and without it
 * any item in the {@code #hbm:press_stamps} tag does. Loaded from {@code data/hbm/recipe/pressing/*.json}.
 */
public record PressRecipe(Ingredient ingredient, Optional<Ingredient> stamp, ItemStack result) implements Recipe<SingleRecipeInput> {

    public boolean acceptsStamp(ItemStack stack) {
        return stamp.isEmpty() || stamp.get().test(stack);
    }

    @Override
    public boolean matches(SingleRecipeInput input, net.minecraft.world.level.Level level) {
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
        return result.copy();
    }

    @Override
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return HbmRecipeSerializers.PRESSING_SERIALIZER.get();
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return (RecipeType<? extends Recipe<SingleRecipeInput>>) (RecipeType<?>) HbmRecipeSerializers.PRESSING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<PressRecipe> {
        public static final MapCodec<PressRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(PressRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("stamp").forGetter(PressRecipe::stamp),
            ItemStack.CODEC.fieldOf("result").forGetter(PressRecipe::result)
        ).apply(instance, PressRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, PressRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, PressRecipe::ingredient,
            ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), PressRecipe::stamp,
            ItemStack.STREAM_CODEC, PressRecipe::result,
            PressRecipe::new
        );

        @Override
        public MapCodec<PressRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PressRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
