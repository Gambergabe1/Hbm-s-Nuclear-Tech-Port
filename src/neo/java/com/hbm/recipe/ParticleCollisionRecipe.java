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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * What comes out when a particle accelerator shoots two items at each other.
 * Loaded from {@code data/<namespace>/recipe/particle_collision/*.json}.
 *
 * @param ingredients the two items, in any order
 * @param results     one or two items
 * @param momentum    how fast they have to be
 * @param linear      whether this takes a linear accelerator instead of a circular one
 */
public record ParticleCollisionRecipe(List<Ingredient> ingredients, List<ItemStack> results, int momentum, boolean linear) implements Recipe<ParticleCollisionRecipe.Input> {
    public record Input(ItemStack first, ItemStack second) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? first : second;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    /** Everything that these two items can become, whatever it takes. */
    public static List<ParticleCollisionRecipe> find(Level level, ItemStack first, ItemStack second) {
        return level.getRecipeManager()
            .getRecipesFor(HbmRecipeSerializers.PARTICLE_COLLISION_TYPE.get(), new Input(first, second), level)
            .stream().map(RecipeHolder::value).toList();
    }

    /** The result with this number, or nothing if there are fewer. */
    public ItemStack result(int index) {
        return index < results.size() ? results.get(index) : ItemStack.EMPTY;
    }

    @Override
    public boolean matches(Input input, Level level) {
        Ingredient one = ingredients.getFirst();
        Ingredient other = ingredients.getLast();
        return one.test(input.first()) && other.test(input.second()) || one.test(input.second()) && other.test(input.first());
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return results.getFirst().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return results.getFirst();
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.PARTICLE_COLLISION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.PARTICLE_COLLISION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<ParticleCollisionRecipe> {
        private static final MapCodec<ParticleCollisionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.listOf(2, 2).fieldOf("ingredients").forGetter(ParticleCollisionRecipe::ingredients),
            ItemStack.STRICT_CODEC.listOf(1, 2).fieldOf("results").forGetter(ParticleCollisionRecipe::results),
            ExtraCodecs.POSITIVE_INT.fieldOf("momentum").forGetter(ParticleCollisionRecipe::momentum),
            Codec.BOOL.optionalFieldOf("linear", false).forGetter(ParticleCollisionRecipe::linear)
        ).apply(instance, ParticleCollisionRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, ParticleCollisionRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(2)), ParticleCollisionRecipe::ingredients,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(2)), ParticleCollisionRecipe::results,
            ByteBufCodecs.VAR_INT, ParticleCollisionRecipe::momentum,
            ByteBufCodecs.BOOL, ParticleCollisionRecipe::linear,
            ParticleCollisionRecipe::new
        );

        @Override
        public MapCodec<ParticleCollisionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ParticleCollisionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
