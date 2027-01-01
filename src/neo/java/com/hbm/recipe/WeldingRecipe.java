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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Arc welder recipe: up to three ingredients and maybe a fluid. Loaded from {@code data/<namespace>/recipe/welding/*.json}.
 *
 * @param duration ticks without upgrades
 * @param power energy per tick without upgrades
 */
public record WeldingRecipe(
    List<SizedIngredient> ingredients,
    Optional<SizedFluidIngredient> fluid,
    ItemStack result,
    int duration,
    int power
) implements Recipe<AssemblerRecipe.Input> {
    public static final int SLOTS = 3;
    public static final int DEFAULT_DURATION = 100;
    public static final int DEFAULT_POWER = 1_000;
    public static final int MAX_POWER = 50_000_000;

    /** Returns how many items to take from each of the {@link #SLOTS} slots, or null if they do not fit the recipe. */
    public int @Nullable [] findConsumption(List<ItemStack> stacks) {
        int[] taken = new int[SLOTS];
        return SolderingRecipe.matchGroup(ingredients, stacks, taken, 0, SLOTS) ? taken : null;
    }

    /** Looks at the items only; the welder checks its tank. */
    @Override
    public boolean matches(AssemblerRecipe.Input input, Level level) {
        return findConsumption(input.stacks()) != null;
    }

    @Override
    public ItemStack assemble(AssemblerRecipe.Input input, HolderLookup.Provider registries) {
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
        return HbmRecipeSerializers.WELDING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.WELDING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<WeldingRecipe> {
        private static final MapCodec<WeldingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf(1, SLOTS).fieldOf("ingredients").forGetter(WeldingRecipe::ingredients),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid").forGetter(WeldingRecipe::fluid),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(WeldingRecipe::result),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(WeldingRecipe::duration),
            Codec.intRange(1, MAX_POWER).optionalFieldOf("power", DEFAULT_POWER).forGetter(WeldingRecipe::power)
        ).apply(instance, WeldingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, WeldingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(SLOTS)), WeldingRecipe::ingredients,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), WeldingRecipe::fluid,
            ItemStack.STREAM_CODEC, WeldingRecipe::result,
            ByteBufCodecs.VAR_INT, WeldingRecipe::duration,
            ByteBufCodecs.VAR_INT, WeldingRecipe::power,
            WeldingRecipe::new
        );

        @Override
        public MapCodec<WeldingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, WeldingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
