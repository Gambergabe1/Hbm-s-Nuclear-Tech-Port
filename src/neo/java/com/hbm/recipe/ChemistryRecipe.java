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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * Chemical plant recipe: up to four counted ingredients and two fluids in, as much out. It needs at least one product.
 * Loaded from {@code data/<namespace>/recipe/chemistry/*.json}.
 *
 * @param duration ticks without upgrades
 */
public record ChemistryRecipe(
    List<SizedIngredient> sizedIngredients,
    List<SizedFluidIngredient> fluidIngredients,
    List<ItemStack> results,
    List<FluidStack> fluidResults,
    int duration
) implements Recipe<AssemblerRecipe.Input> {
    public static final int MAX_ITEMS = 4;
    public static final int MAX_FLUIDS = 2;
    public static final int DEFAULT_DURATION = 100;

    /** The plant also checks its tanks, which this cannot see. */
    @Override
    public boolean matches(AssemblerRecipe.Input input, Level level) {
        return IngredientMatcher.findConsumption(sizedIngredients, input.stacks()) != null;
    }

    @Override
    public ItemStack assemble(AssemblerRecipe.Input input, HolderLookup.Provider registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return results.isEmpty() ? ItemStack.EMPTY : results.getFirst();
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.CHEMISTRY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CHEMISTRY_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<ChemistryRecipe> {
        private static final MapCodec<ChemistryRecipe> CODEC = RecordCodecBuilder.<ChemistryRecipe>mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf(0, MAX_ITEMS).optionalFieldOf("ingredients", List.of()).forGetter(ChemistryRecipe::sizedIngredients),
            SizedFluidIngredient.FLAT_CODEC.listOf(0, MAX_FLUIDS).optionalFieldOf("fluid_ingredients", List.of()).forGetter(ChemistryRecipe::fluidIngredients),
            ItemStack.STRICT_CODEC.listOf(0, MAX_ITEMS).optionalFieldOf("results", List.of()).forGetter(ChemistryRecipe::results),
            FluidStack.CODEC.listOf(0, MAX_FLUIDS).optionalFieldOf("fluid_results", List.of()).forGetter(ChemistryRecipe::fluidResults),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(ChemistryRecipe::duration)
        ).apply(instance, ChemistryRecipe::new)).validate(recipe -> recipe.results.isEmpty() && recipe.fluidResults.isEmpty()
            ? DataResult.error(() -> "A chemistry recipe needs a result")
            : DataResult.success(recipe));

        private static final StreamCodec<RegistryFriendlyByteBuf, ChemistryRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ITEMS)), ChemistryRecipe::sizedIngredients,
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FLUIDS)), ChemistryRecipe::fluidIngredients,
            ItemStack.LIST_STREAM_CODEC, ChemistryRecipe::results,
            FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FLUIDS)), ChemistryRecipe::fluidResults,
            ByteBufCodecs.VAR_INT, ChemistryRecipe::duration,
            ChemistryRecipe::new
        );

        @Override
        public MapCodec<ChemistryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChemistryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
