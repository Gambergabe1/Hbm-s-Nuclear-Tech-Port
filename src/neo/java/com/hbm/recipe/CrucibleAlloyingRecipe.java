package com.hbm.recipe;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Turns molten metals into others inside a crucible that holds the template. Loaded from
 * {@code data/<namespace>/recipe/crucible_alloying/*.json}.
 *
 * @param interval how many ticks pass from one time to the next
 * @param icon     stands for the recipe in the template folder
 */
public record CrucibleAlloyingRecipe(List<Metal> ingredients, List<Metal> results, int interval, Optional<Holder<Item>> icon) implements FoundryRecipe {
    /** How much of a material the recipe takes each time. */
    public int input(Holder<FoundryMaterial> material) {
        return amount(ingredients, material);
    }

    public int output(Holder<FoundryMaterial> material) {
        return amount(results, material);
    }

    public int totalInput() {
        return ingredients.stream().mapToInt(Metal::amount).sum();
    }

    private static int amount(List<Metal> metals, Holder<FoundryMaterial> material) {
        return metals.stream().filter(metal -> metal.material().equals(material)).mapToInt(Metal::amount).sum();
    }

    /** Recipes of this type are picked by template. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return iconStack();
    }

    public ItemStack iconStack() {
        return icon.map(ItemStack::new).orElseGet(() -> new ItemStack(HbmItems.CRUCIBLE_TEMPLATE.get()));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.CRUCIBLE_ALLOYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.CRUCIBLE_ALLOYING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CrucibleAlloyingRecipe> {
        private static final MapCodec<CrucibleAlloyingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Metal.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("ingredients").forGetter(CrucibleAlloyingRecipe::ingredients),
            Metal.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("results").forGetter(CrucibleAlloyingRecipe::results),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 1).forGetter(CrucibleAlloyingRecipe::interval),
            BuiltInRegistries.ITEM.holderByNameCodec().optionalFieldOf("icon").forGetter(CrucibleAlloyingRecipe::icon)
        ).apply(instance, CrucibleAlloyingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CrucibleAlloyingRecipe> STREAM_CODEC = StreamCodec.composite(
            Metal.STREAM_CODEC.apply(ByteBufCodecs.list()), CrucibleAlloyingRecipe::ingredients,
            Metal.STREAM_CODEC.apply(ByteBufCodecs.list()), CrucibleAlloyingRecipe::results,
            ByteBufCodecs.VAR_INT, CrucibleAlloyingRecipe::interval,
            ByteBufCodecs.holderRegistry(Registries.ITEM).apply(ByteBufCodecs::optional), CrucibleAlloyingRecipe::icon,
            CrucibleAlloyingRecipe::new
        );

        @Override
        public MapCodec<CrucibleAlloyingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CrucibleAlloyingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
