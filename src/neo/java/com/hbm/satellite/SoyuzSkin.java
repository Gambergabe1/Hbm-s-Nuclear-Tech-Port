package com.hbm.satellite;

import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An item that the Soyuz launcher takes as a rocket; {@code data/hbm/data_maps/item/soyuz_rockets.json}.
 *
 * @param label    what the tooltip calls its looks
 * @param textures the folder with the textures of its parts
 */
public record SoyuzSkin(Component label, ResourceLocation textures) {
    public static final Codec<SoyuzSkin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("label").forGetter(SoyuzSkin::label),
        ResourceLocation.CODEC.fieldOf("textures").forGetter(SoyuzSkin::textures)
    ).apply(instance, SoyuzSkin::new));

    /** Null if the item is no such rocket. */
    @Nullable
    public static SoyuzSkin of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.SOYUZ_ROCKETS);
    }

    public ResourceLocation texture(String part) {
        return textures.withSuffix("/" + part + ".png");
    }
}
