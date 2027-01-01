package com.hbm.rbmk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Everything that changes about a fuel rod while it burns.
 *
 * @param yield    remaining fuel, counted in absorbed flux
 * @param xenon    xenon poisoning in percent
 * @param coreHeat core temperature in °C
 * @param hullHeat skin temperature in °C
 * @param meltdown hull failure in percent; at 100 the rod dumps its heat into the column
 */
public record RBMKFuelState(double yield, double xenon, double coreHeat, double hullHeat, double meltdown) {
    public static final double AMBIENT = 20.0D;

    public static final Codec<RBMKFuelState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.DOUBLE.fieldOf("yield").forGetter(RBMKFuelState::yield),
        Codec.DOUBLE.optionalFieldOf("xenon", 0.0D).forGetter(RBMKFuelState::xenon),
        Codec.DOUBLE.optionalFieldOf("core_heat", AMBIENT).forGetter(RBMKFuelState::coreHeat),
        Codec.DOUBLE.optionalFieldOf("hull_heat", AMBIENT).forGetter(RBMKFuelState::hullHeat),
        Codec.DOUBLE.optionalFieldOf("meltdown", 0.0D).forGetter(RBMKFuelState::meltdown)
    ).apply(instance, RBMKFuelState::new));

    public static final StreamCodec<ByteBuf, RBMKFuelState> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, RBMKFuelState::yield,
        ByteBufCodecs.DOUBLE, RBMKFuelState::xenon,
        ByteBufCodecs.DOUBLE, RBMKFuelState::coreHeat,
        ByteBufCodecs.DOUBLE, RBMKFuelState::hullHeat,
        ByteBufCodecs.DOUBLE, RBMKFuelState::meltdown,
        RBMKFuelState::new
    );

    public static RBMKFuelState fresh(double yield) {
        return new RBMKFuelState(yield, 0.0D, AMBIENT, AMBIENT, 0.0D);
    }
}
