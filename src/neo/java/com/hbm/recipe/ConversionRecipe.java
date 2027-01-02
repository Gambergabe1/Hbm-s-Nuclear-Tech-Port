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
import org.jetbrains.annotations.Nullable;

/** One item becomes another. What the number behind it means depends on the machine. */
public record ConversionRecipe(Kind kind, Ingredient ingredient, ItemStack result, int cost) implements Recipe<SingleRecipeInput> {
    public enum Kind {
        /** Nuclear transmutation device, {@code recipe/transmuting/*.json}: energy in HE. */
        TRANSMUTING("power", 5_000_000),
        /** Breeding reactor, {@code recipe/breeding/*.json}: the heat level that finishes one item in 1,000 ticks. */
        BREEDING("heat", 1),
        /** Fusion reactor, {@code recipe/fusion_breeding/*.json}: the breeding level that the plasma needs. Ordinary breeding works there too. */
        FUSION_BREEDING("heat", 1),
        /** Spent fuel pool drum, {@code recipe/waste_cooling/*.json}: average ticks with water on one side. */
        WASTE_COOLING("duration", 72_000);

        private final String costName;
        private final int defaultCost;

        Kind(String costName, int defaultCost) {
            this.costName = costName;
            this.defaultCost = defaultCost;
        }

        public RecipeType<ConversionRecipe> type() {
            return switch (this) {
                case TRANSMUTING -> HbmRecipeSerializers.TRANSMUTING_TYPE.get();
                case BREEDING -> HbmRecipeSerializers.BREEDING_TYPE.get();
                case FUSION_BREEDING -> HbmRecipeSerializers.FUSION_BREEDING_TYPE.get();
                case WASTE_COOLING -> HbmRecipeSerializers.WASTE_COOLING_TYPE.get();
            };
        }

        private RecipeSerializer<?> serializer() {
            return switch (this) {
                case TRANSMUTING -> HbmRecipeSerializers.TRANSMUTING_SERIALIZER.get();
                case BREEDING -> HbmRecipeSerializers.BREEDING_SERIALIZER.get();
                case FUSION_BREEDING -> HbmRecipeSerializers.FUSION_BREEDING_SERIALIZER.get();
                case WASTE_COOLING -> HbmRecipeSerializers.WASTE_COOLING_SERIALIZER.get();
            };
        }
    }

    public static boolean isIngredient(@Nullable Level level, Kind kind, ItemStack stack) {
        return level != null && level.getRecipeManager().getAllRecipesFor(kind.type()).stream().anyMatch(holder -> holder.value().ingredient.test(stack));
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
        return kind.serializer();
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type();
    }

    public static final class Serializer implements RecipeSerializer<ConversionRecipe> {
        private final MapCodec<ConversionRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, ConversionRecipe> streamCodec;

        public Serializer(Kind kind) {
            codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ConversionRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ConversionRecipe::result),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf(kind.costName, kind.defaultCost).forGetter(ConversionRecipe::cost)
            ).apply(instance, (ingredient, result, cost) -> new ConversionRecipe(kind, ingredient, result, cost)));
            streamCodec = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ConversionRecipe::ingredient,
                ItemStack.STREAM_CODEC, ConversionRecipe::result,
                ByteBufCodecs.VAR_INT, ConversionRecipe::cost,
                (ingredient, result, cost) -> new ConversionRecipe(kind, ingredient, result, cost)
            );
        }

        @Override
        public MapCodec<ConversionRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ConversionRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
