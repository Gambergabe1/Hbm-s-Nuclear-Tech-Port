package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.Optional;

/**
 * Something that can be ordered from one of the Bobmazon catalogs. Loaded from {@code data/<namespace>/recipe/bobmazon/*.json}.
 *
 * @param price in bottle caps
 * @param requirement the advancement that a customer needs
 * @param review what others think of it
 * @param position offers with a lower one come first
 */
public record BobmazonOffer(Catalog catalog, ItemStack result, int price, Optional<Requirement> requirement, Optional<Review> review, int position)
    implements Recipe<SingleRecipeInput> {
    public enum Catalog implements StringRepresentable {
        MATERIALS("materials"),
        MACHINES("machines"),
        WEAPONS("weapons"),
        TOOLS("tools"),
        HIDDEN("hidden");

        private static final Codec<Catalog> CODEC = StringRepresentable.fromEnum(Catalog::values);
        private final String name;

        Catalog(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** @param icon stands for the advancement, which clients need not know */
    public record Requirement(ResourceLocation advancement, ItemStack icon) {
        private static final Codec<Requirement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("advancement").forGetter(Requirement::advancement),
            ItemStack.STRICT_SINGLE_ITEM_CODEC.optionalFieldOf("icon", ItemStack.EMPTY).forGetter(Requirement::icon)
        ).apply(instance, Requirement::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Requirement> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, Requirement::advancement,
            ItemStack.OPTIONAL_STREAM_CODEC, Requirement::icon,
            Requirement::new
        );
    }

    /** @param rating up to ten half stars */
    public record Review(int rating, Component comment, Optional<Component> author) {
        private static final Codec<Review> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 10).optionalFieldOf("rating", 0).forGetter(Review::rating),
            ComponentSerialization.CODEC.fieldOf("comment").forGetter(Review::comment),
            ComponentSerialization.CODEC.optionalFieldOf("author").forGetter(Review::author)
        ).apply(instance, Review::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Review> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Review::rating,
            ComponentSerialization.STREAM_CODEC, Review::comment,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Review::author,
            Review::new
        );
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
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
        return HbmRecipeSerializers.BOBMAZON_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.BOBMAZON_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<BobmazonOffer> {
        private static final MapCodec<BobmazonOffer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Catalog.CODEC.fieldOf("catalog").forGetter(BobmazonOffer::catalog),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(BobmazonOffer::result),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("price").forGetter(BobmazonOffer::price),
            Requirement.CODEC.optionalFieldOf("requirement").forGetter(BobmazonOffer::requirement),
            Review.CODEC.optionalFieldOf("review").forGetter(BobmazonOffer::review),
            Codec.INT.optionalFieldOf("position", 1000).forGetter(BobmazonOffer::position)
        ).apply(instance, BobmazonOffer::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, BobmazonOffer> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(Catalog.class), BobmazonOffer::catalog,
            ItemStack.STREAM_CODEC, BobmazonOffer::result,
            ByteBufCodecs.VAR_INT, BobmazonOffer::price,
            ByteBufCodecs.optional(Requirement.STREAM_CODEC), BobmazonOffer::requirement,
            ByteBufCodecs.optional(Review.STREAM_CODEC), BobmazonOffer::review,
            ByteBufCodecs.VAR_INT, BobmazonOffer::position,
            BobmazonOffer::new
        );

        @Override
        public MapCodec<BobmazonOffer> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BobmazonOffer> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
