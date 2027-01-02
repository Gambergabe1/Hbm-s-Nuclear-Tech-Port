package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * What can be made with the Book of Boxcars.
 * Loaded from {@code data/<namespace>/recipe/book_crafting/*.json}.
 *
 * @param ingredients up to four items in the order that one reads in; empty slots between them do not matter
 */
public record BookCraftingRecipe(List<Ingredient> ingredients, ItemStack result) implements Recipe<CraftingInput> {
    private static final int MAX_INGREDIENTS = 4;

    @Override
    public boolean matches(CraftingInput input, Level level) {
        List<ItemStack> items = input.items().stream().filter(stack -> !stack.isEmpty()).toList();
        if (items.size() != ingredients.size()) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            if (!ingredients.get(i).test(items.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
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
        return HbmRecipeSerializers.BOOK_CRAFTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.BOOK_CRAFTING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<BookCraftingRecipe> {
        private static final MapCodec<BookCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(BookCraftingRecipe::ingredients),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(BookCraftingRecipe::result)
        ).apply(instance, BookCraftingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, BookCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), BookCraftingRecipe::ingredients,
            ItemStack.STREAM_CODEC, BookCraftingRecipe::result,
            BookCraftingRecipe::new
        );

        @Override
        public MapCodec<BookCraftingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BookCraftingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
