package com.hbm.missile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Coordinates that a designator remembers; missiles find the ground on their own. */
public record MissileTarget(int x, int z) {
    public static final Codec<MissileTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("x").forGetter(MissileTarget::x),
        Codec.INT.fieldOf("z").forGetter(MissileTarget::z)
    ).apply(instance, MissileTarget::new));
    public static final StreamCodec<ByteBuf, MissileTarget> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, MissileTarget::x,
        ByteBufCodecs.INT, MissileTarget::z,
        MissileTarget::new
    );
}
