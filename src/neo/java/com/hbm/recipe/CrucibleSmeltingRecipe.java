package com.hbm.recipe;

import com.hbm.foundry.Metal;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;

/** What an item melts into. Loaded from {@code data/<namespace>/recipe/crucible_smelting/*.json}. */
public record CrucibleSmeltingRecipe(Ingredient ingredient, List<Metal> results) implements FoundryRecipe {
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.CRUCIBLE_SMELTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CRUCIBLE_SMELTING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CrucibleSmeltingRecipe> {
        private static final MapCodec<CrucibleSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CrucibleSmeltingRecipe::ingredient),
            Metal.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("results").forGetter(CrucibleSmeltingRecipe::results)
        ).apply(instance, CrucibleSmeltingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CrucibleSmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CrucibleSmeltingRecipe::ingredient,
            Metal.STREAM_CODEC.apply(ByteBufCodecs.list()), CrucibleSmeltingRecipe::results,
            CrucibleSmeltingRecipe::new
        );

        @Override
        public MapCodec<CrucibleSmeltingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CrucibleSmeltingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
