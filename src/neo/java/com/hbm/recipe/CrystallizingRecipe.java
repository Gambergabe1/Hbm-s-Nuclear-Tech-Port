package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Ore acidizer recipe: an item soaks in a fluid, usually an acid.
 * Loaded from {@code data/<namespace>/recipe/crystallizing/*.json}.
 *
 * @param duration ticks without upgrades
 */
public record CrystallizingRecipe(Ingredient ingredient, SizedFluidIngredient fluid, ItemStack result, int duration) implements Recipe<CrystallizingRecipe.Input> {
    public static final int DEFAULT_DURATION = 600;

    public record Input(ItemStack stack, FluidStack fluid) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return stack;
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /** Looks at the kind of fluid only; the amount decides when the machine starts. */
    @Override
    public boolean matches(Input input, Level level) {
        return ingredient.test(input.stack) && fluid.ingredient().test(input.fluid);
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
        return HbmRecipeSerializers.CRYSTALLIZING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CRYSTALLIZING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CrystallizingRecipe> {
        private static final MapCodec<CrystallizingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CrystallizingRecipe::ingredient),
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(CrystallizingRecipe::fluid),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CrystallizingRecipe::result),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(CrystallizingRecipe::duration)
        ).apply(instance, CrystallizingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CrystallizingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CrystallizingRecipe::ingredient,
            SizedFluidIngredient.STREAM_CODEC, CrystallizingRecipe::fluid,
            ItemStack.STREAM_CODEC, CrystallizingRecipe::result,
            ByteBufCodecs.VAR_INT, CrystallizingRecipe::duration,
            CrystallizingRecipe::new
        );

        @Override
        public MapCodec<CrystallizingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CrystallizingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
