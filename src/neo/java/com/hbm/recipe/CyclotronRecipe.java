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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Cyclotron recipe: shoots particles at a target and turns it into something else.
 * Loaded from {@code data/<namespace>/recipe/cyclotron/*.json}.
 *
 * @param box        the box with the particles; one is used up each time
 * @param antimatter how many millibuckets of antimatter this makes on the side
 */
public record CyclotronRecipe(Ingredient ingredient, Ingredient box, ItemStack result, int antimatter) implements Recipe<CyclotronRecipe.Input> {
    public record Input(ItemStack target, ItemStack box) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? target : box;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    @Override
    public boolean matches(Input input, Level level) {
        return box.test(input.box()) && ingredient.test(input.target());
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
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
        return HbmRecipeSerializers.CYCLOTRON_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CYCLOTRON_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CyclotronRecipe> {
        private static final MapCodec<CyclotronRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CyclotronRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.fieldOf("box").forGetter(CyclotronRecipe::box),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CyclotronRecipe::result),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("antimatter", 0).forGetter(CyclotronRecipe::antimatter)
        ).apply(instance, CyclotronRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CyclotronRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CyclotronRecipe::ingredient,
            Ingredient.CONTENTS_STREAM_CODEC, CyclotronRecipe::box,
            ItemStack.STREAM_CODEC, CyclotronRecipe::result,
            ByteBufCodecs.VAR_INT, CyclotronRecipe::antimatter,
            CyclotronRecipe::new
        );

        @Override
        public MapCodec<CyclotronRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CyclotronRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
