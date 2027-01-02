package com.hbm.gun;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

/**
 * What an item does when it is dropped.
 *
 * @param impact what a projectile could do as well
 * @param lifts  a piece of the world that it takes up into the air
 */
public record VolatileItem(Ammunition.Impact impact, Optional<Levitation> lifts) {
    public static final Codec<VolatileItem> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Ammunition.Impact.MAP_CODEC.forGetter(VolatileItem::impact),
        Levitation.CODEC.optionalFieldOf("lifts").forGetter(VolatileItem::lifts)
    ).apply(instance, VolatileItem::new));
}
