package com.hbm.guide;

import com.hbm.HbmNuclearTech;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import java.util.List;
import java.util.Optional;

/**
 * What is in a manual. Add more in {@code data/<namespace>/hbm/guide_book}.
 *
 * @param title what is on the cover; {@code $} starts a new line
 */
public record GuideBook(Component title, List<Page> pages) {
    public static final ResourceKey<Registry<GuideBook>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "guide_book"));

    private static final Codec<GuideBook> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("title").forGetter(GuideBook::title),
        Page.CODEC.listOf(1, 1000).fieldOf("pages").forGetter(GuideBook::pages)
    ).apply(instance, GuideBook::new));

    public static final Codec<Holder<GuideBook>> CODEC = RegistryFixedCodec.create(REGISTRY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<GuideBook>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY);

    public record Page(Optional<Component> title, Optional<Component> text, Optional<Image> image) {
        private static final Codec<Page> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ComponentSerialization.CODEC.optionalFieldOf("title").forGetter(Page::title),
            ComponentSerialization.CODEC.optionalFieldOf("text").forGetter(Page::text),
            Image.CODEC.optionalFieldOf("image").forGetter(Page::image)
        ).apply(instance, Page::new));
    }

    /**
     * A page is 100 pixels wide, and has room for text and images between 30 and 150.
     *
     * @param texture the whole of it is drawn
     * @param y how far down it is
     */
    public record Image(ResourceLocation texture, int y, int width, int height) {
        private static final Codec<Image> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Image::texture),
            Codec.intRange(0, 180).fieldOf("y").forGetter(Image::y),
            ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(Image::width),
            ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(Image::height)
        ).apply(instance, Image::new));
    }

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }

    /** The title in one line. */
    public Component name() {
        return Component.literal(title.getString().replace('$', ' '));
    }
}
