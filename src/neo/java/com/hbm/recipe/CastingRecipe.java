package com.hbm.recipe;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * What a mold makes out of a material. How much it takes is up to the mold, see {@code HbmDataMaps.MOLDS}. Loaded from
 * {@code data/<namespace>/recipe/casting/*.json}.
 */
public record CastingRecipe(Ingredient mold, Holder<FoundryMaterial> material, ItemStack result) implements FoundryRecipe {
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return mold.test(input.item());
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.CASTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CASTING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CastingRecipe> {
        private static final MapCodec<CastingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("mold").forGetter(CastingRecipe::mold),
            FoundryMaterial.CODEC.fieldOf("material").forGetter(CastingRecipe::material),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CastingRecipe::result)
        ).apply(instance, CastingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CastingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CastingRecipe::mold,
            FoundryMaterial.STREAM_CODEC, CastingRecipe::material,
            ItemStack.STREAM_CODEC, CastingRecipe::result,
            CastingRecipe::new
        );

        @Override
        public MapCodec<CastingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CastingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
