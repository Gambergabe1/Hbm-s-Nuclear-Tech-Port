package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Assembly machine recipe: up to {@link #MAX_INGREDIENTS} counted ingredients in any order, one output.
 * Loaded from {@code data/<namespace>/recipe/assembling/*.json}.
 *
 * @param duration ticks without upgrades
 */
public record AssemblerRecipe(List<SizedIngredient> sizedIngredients, ItemStack result, int duration) implements Recipe<AssemblerRecipe.Input> {
    public static final int MAX_INGREDIENTS = 12;
    public static final int DEFAULT_DURATION = 100;

    public record Input(List<ItemStack> stacks) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return stacks.get(index);
        }

        @Override
        public int size() {
            return stacks.size();
        }
    }

    /** Returns how many items to take from each stack, or null if something is missing. */
    public int @Nullable [] findConsumption(List<ItemStack> stacks) {
        int[] taken = new int[stacks.size()];
        for (SizedIngredient sized : sizedIngredients) {
            int missing = sized.count();
            for (int slot = 0; slot < taken.length && missing > 0; slot++) {
                ItemStack stack = stacks.get(slot);
                int available = stack.getCount() - taken[slot];
                if (available > 0 && sized.ingredient().test(stack)) {
                    int used = Math.min(available, missing);
                    taken[slot] += used;
                    missing -= used;
                }
            }
            if (missing > 0) {
                return null;
            }
        }
        return taken;
    }

    @Override
    public boolean matches(Input input, Level level) {
        return findConsumption(input.stacks()) != null;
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
        return HbmRecipeSerializers.ASSEMBLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.ASSEMBLING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<AssemblerRecipe> {
        private static final MapCodec<AssemblerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.nonEmptyList(SizedIngredient.FLAT_CODEC.listOf(1, MAX_INGREDIENTS)).fieldOf("ingredients").forGetter(AssemblerRecipe::sizedIngredients),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AssemblerRecipe::result),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(AssemblerRecipe::duration)
        ).apply(instance, AssemblerRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, AssemblerRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), AssemblerRecipe::sizedIngredients,
            ItemStack.STREAM_CODEC, AssemblerRecipe::result,
            ByteBufCodecs.VAR_INT, AssemblerRecipe::duration,
            AssemblerRecipe::new
        );

        @Override
        public MapCodec<AssemblerRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AssemblerRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
