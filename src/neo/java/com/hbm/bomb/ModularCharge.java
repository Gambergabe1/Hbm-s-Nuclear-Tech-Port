package com.hbm.bomb;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

/**
 * What an item adds to a modular bomb, or what a bucket of a fluid does.
 *
 * @param amount     how much of the payload it is
 * @param multiplier what the payload of the whole bomb is multiplied by
 */
public record ModularCharge(Payload payload, float amount, float multiplier) {
    public static final Codec<ModularCharge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Payload.CODEC.fieldOf("payload").forGetter(ModularCharge::payload),
        Codec.floatRange(0.0F, Float.MAX_VALUE).optionalFieldOf("amount", 0.0F).forGetter(ModularCharge::amount),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("multiplier", 1.0F).forGetter(ModularCharge::multiplier)
    ).apply(instance, ModularCharge::new));
}
