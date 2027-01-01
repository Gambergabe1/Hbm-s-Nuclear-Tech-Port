package com.hbm.foundry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/** An amount of a material, see {@link FoundryUnits}. */
public record Metal(Holder<FoundryMaterial> material, int amount) {
    public static final Codec<Metal> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        FoundryMaterial.CODEC.fieldOf("material").forGetter(Metal::material),
        ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(Metal::amount)
    ).apply(instance, Metal::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Metal> STREAM_CODEC = StreamCodec.composite(
        FoundryMaterial.STREAM_CODEC, Metal::material,
        ByteBufCodecs.VAR_INT, Metal::amount,
        Metal::new
    );

    /** The name and the amount. */
    public MutableComponent describe(boolean exact) {
        return Component.empty().append(material.value().name()).append(": ").append(FoundryUnits.format(amount, exact));
    }
}
