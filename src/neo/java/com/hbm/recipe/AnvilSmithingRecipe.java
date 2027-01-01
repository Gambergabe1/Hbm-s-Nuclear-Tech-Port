package com.hbm.recipe;

import com.hbm.item.HotItem;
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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * Two stacks worked into one thing in the upper slots of an anvil.
 * Loaded from {@code data/<namespace>/recipe/anvil_smithing/*.json}.
 *
 * @param pattern whether the left stack is only a pattern: it has to have the exact size and is not used up
 */
public record AnvilSmithingRecipe(SizedIngredient left, SizedIngredient right, ItemStack result, int tier, boolean pattern) implements Recipe<AnvilSmithingRecipe.Input> {
    public record Input(ItemStack left, ItemStack right, int tier) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? left : right;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    /** Things that have to be forged hot only work while they are. */
    @Override
    public boolean matches(Input input, Level level) {
        return input.tier >= tier
            && left.test(input.left) && right.test(input.right)
            && (!pattern || input.left.getCount() == left.count())
            && HotItem.canForge(input.left) && HotItem.canForge(input.right);
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        ItemStack made = result.copy();
        if (input.left.getItem() instanceof HotItem && input.right.getItem() instanceof HotItem) {
            HotItem.setHeat(made, (HotItem.getHeat(input.left) + HotItem.getHeat(input.right)) / 2.0F);
        }
        return made;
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
        return HbmRecipeSerializers.ANVIL_SMITHING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.ANVIL_SMITHING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<AnvilSmithingRecipe> {
        private static final MapCodec<AnvilSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.fieldOf("left").forGetter(AnvilSmithingRecipe::left),
            SizedIngredient.FLAT_CODEC.fieldOf("right").forGetter(AnvilSmithingRecipe::right),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AnvilSmithingRecipe::result),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("tier", 1).forGetter(AnvilSmithingRecipe::tier),
            Codec.BOOL.optionalFieldOf("pattern", false).forGetter(AnvilSmithingRecipe::pattern)
        ).apply(instance, AnvilSmithingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, AnvilSmithingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, AnvilSmithingRecipe::left,
            SizedIngredient.STREAM_CODEC, AnvilSmithingRecipe::right,
            ItemStack.STREAM_CODEC, AnvilSmithingRecipe::result,
            ByteBufCodecs.VAR_INT, AnvilSmithingRecipe::tier,
            ByteBufCodecs.BOOL, AnvilSmithingRecipe::pattern,
            AnvilSmithingRecipe::new
        );

        @Override
        public MapCodec<AnvilSmithingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AnvilSmithingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
