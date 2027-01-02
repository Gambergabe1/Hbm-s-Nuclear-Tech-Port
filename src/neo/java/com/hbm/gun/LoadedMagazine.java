package com.hbm.gun;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

/** What is in the magazine of a gun. */
public record LoadedMagazine(Holder<Item> ammo, int rounds) {
    public static final Codec<LoadedMagazine> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("ammo").forGetter(LoadedMagazine::ammo),
        ExtraCodecs.POSITIVE_INT.fieldOf("rounds").forGetter(LoadedMagazine::rounds)
    ).apply(instance, LoadedMagazine::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, LoadedMagazine> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.holderRegistry(Registries.ITEM), LoadedMagazine::ammo,
        ByteBufCodecs.VAR_INT, LoadedMagazine::rounds,
        LoadedMagazine::new
    );
}
