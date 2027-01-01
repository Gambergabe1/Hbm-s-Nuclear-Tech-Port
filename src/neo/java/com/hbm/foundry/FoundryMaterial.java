package com.hbm.foundry;

import com.hbm.HbmNuclearTech;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

/**
 * Something a crucible can melt, from {@code data/<namespace>/hbm/foundry_material/*.json}.
 *
 * @param lightColor  of the highlights of solid scraps
 * @param darkColor   of their shadows
 * @param moltenColor while it is liquid
 * @param castable    whether it can be poured; additives only go into alloys
 */
public record FoundryMaterial(Component name, int lightColor, int darkColor, int moltenColor, boolean castable) {
    public static final ResourceKey<Registry<FoundryMaterial>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "foundry_material"));

    private static final Codec<Integer> COLOR = TextColor.CODEC.xmap(TextColor::getValue, TextColor::fromRgb);
    private static final Codec<FoundryMaterial> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("name").forGetter(FoundryMaterial::name),
        COLOR.fieldOf("light_color").forGetter(FoundryMaterial::lightColor),
        COLOR.fieldOf("dark_color").forGetter(FoundryMaterial::darkColor),
        COLOR.fieldOf("molten_color").forGetter(FoundryMaterial::moltenColor),
        Codec.BOOL.optionalFieldOf("castable", true).forGetter(FoundryMaterial::castable)
    ).apply(instance, FoundryMaterial::new));

    public static final Codec<Holder<FoundryMaterial>> CODEC = RegistryFixedCodec.create(REGISTRY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<FoundryMaterial>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY);

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }
}
