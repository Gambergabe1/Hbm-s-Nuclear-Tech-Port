package com.hbm.siren;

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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

/**
 * Something that a siren can play. Add more in {@code data/<namespace>/hbm/siren_track}.
 *
 * @param range how far away one can hear it, in blocks
 */
public record SirenTrack(Component name, Holder<SoundEvent> sound, Type type, TextColor color, int range) {
    public static final ResourceKey<Registry<SirenTrack>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "siren_track"));

    private static final Codec<SirenTrack> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("name").forGetter(SirenTrack::name),
        SoundEvent.CODEC.fieldOf("sound").forGetter(SirenTrack::sound),
        Type.CODEC.optionalFieldOf("type", Type.LOOP).forGetter(SirenTrack::type),
        TextColor.CODEC.optionalFieldOf("color", TextColor.fromRgb(0xFFFFFF)).forGetter(SirenTrack::color),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("range", 50).forGetter(SirenTrack::range)
    ).apply(instance, SirenTrack::new));

    public static final Codec<Holder<SirenTrack>> CODEC = RegistryFixedCodec.create(REGISTRY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<SirenTrack>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY);

    public enum Type implements StringRepresentable {
        LOOP("loop"),
        PASS("pass"),
        SOUND("sound");

        static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }

    public Component typeText() {
        return Component.translatable("desc.siren_track.type", type.name());
    }

    public Component rangeText() {
        return Component.translatable("desc.siren_track.volume", range);
    }
}
