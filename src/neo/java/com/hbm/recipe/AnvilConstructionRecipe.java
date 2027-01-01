package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Something a player picks from the list of an anvil and pays for from the inventory.
 * Loaded from {@code data/<namespace>/recipe/anvil_construction/*.json}.
 *
 * @param chances how likely each result is, from 0 to 1; results without one are certain
 * @param tier    the lowest tier of anvil that can do this
 * @param maxTier the highest one
 * @param kind    the mark on the icon, or nothing to pick one by the number of ingredients and results
 */
public record AnvilConstructionRecipe(
    List<SizedIngredient> sizedIngredients,
    List<ItemStack> results,
    List<Float> chances,
    int tier,
    int maxTier,
    Optional<Kind> kind
) implements Recipe<AssemblerRecipe.Input> {
    public static final int MAX_INGREDIENTS = 12;
    public static final int MAX_RESULTS = 12;

    public enum Kind implements StringRepresentable {
        NONE("none"),
        CONSTRUCTION("construction"),
        RECYCLING("recycling"),
        SMITHING("smithing");

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public boolean worksOn(int anvilTier) {
        return anvilTier >= tier && anvilTier <= maxTier;
    }

    public Kind kindOrDefault() {
        boolean manyIn = sizedIngredients.size() > 1;
        boolean manyOut = results.size() > 1;
        return kind.orElse(manyIn ? manyOut ? Kind.NONE : Kind.CONSTRUCTION : manyOut ? Kind.RECYCLING : Kind.SMITHING);
    }

    public float chance(int result) {
        return result < chances.size() ? chances.get(result) : 1.0F;
    }

    public List<ItemStack> roll(RandomSource random) {
        List<ItemStack> rolled = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            if (random.nextFloat() < chance(i)) {
                rolled.add(results.get(i).copy());
            }
        }
        return rolled;
    }

    /** What stands for the recipe in the list: the thing taken apart, or else the thing made. */
    public ItemStack icon() {
        if (kindOrDefault() == Kind.RECYCLING) {
            ItemStack[] items = sizedIngredients.getFirst().getItems();
            if (items.length > 0) {
                return items[0];
            }
        }
        return results.getFirst();
    }

    @Override
    public boolean matches(AssemblerRecipe.Input input, Level level) {
        return IngredientMatcher.findConsumption(sizedIngredients, input.stacks()) != null;
    }

    @Override
    public ItemStack assemble(AssemblerRecipe.Input input, HolderLookup.Provider registries) {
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
        return HbmRecipeSerializers.ANVIL_CONSTRUCTION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.ANVIL_CONSTRUCTION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<AnvilConstructionRecipe> {
        private static final MapCodec<AnvilConstructionRecipe> CODEC = RecordCodecBuilder.<AnvilConstructionRecipe>mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(AnvilConstructionRecipe::sizedIngredients),
            ItemStack.STRICT_CODEC.listOf(1, MAX_RESULTS).fieldOf("results").forGetter(AnvilConstructionRecipe::results),
            Codec.floatRange(0.0F, 1.0F).listOf(0, MAX_RESULTS).optionalFieldOf("chances", List.of()).forGetter(AnvilConstructionRecipe::chances),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("tier", 1).forGetter(AnvilConstructionRecipe::tier),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("max_tier", Integer.MAX_VALUE).forGetter(AnvilConstructionRecipe::maxTier),
            StringRepresentable.fromEnum(Kind::values).optionalFieldOf("kind").forGetter(AnvilConstructionRecipe::kind)
        ).apply(instance, AnvilConstructionRecipe::new)).validate(recipe -> recipe.chances.size() > recipe.results.size()
            ? DataResult.error(() -> "More chances than results")
            : DataResult.success(recipe));

        private static final StreamCodec<RegistryFriendlyByteBuf, AnvilConstructionRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), AnvilConstructionRecipe::sizedIngredients,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_RESULTS)), AnvilConstructionRecipe::results,
            ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(MAX_RESULTS)), AnvilConstructionRecipe::chances,
            ByteBufCodecs.VAR_INT, AnvilConstructionRecipe::tier,
            ByteBufCodecs.VAR_INT, AnvilConstructionRecipe::maxTier,
            ByteBufCodecs.optional(NeoForgeStreamCodecs.enumCodec(Kind.class)), AnvilConstructionRecipe::kind,
            AnvilConstructionRecipe::new
        );

        @Override
        public MapCodec<AnvilConstructionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AnvilConstructionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
