package com.hbm.gun;

import com.mojang.serialization.Codec;

/** On their own, because {@link Ammunition} and the records inside it would otherwise wait for each other to load. */
final class GunCodecs {
    static final Codec<Float> NON_NEGATIVE = Codec.floatRange(0.0F, Float.MAX_VALUE);
    static final Codec<Float> CHANCE = Codec.floatRange(0.0F, 1.0F);

    private GunCodecs() {
    }
}
