package com.hbm.bomb;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

/**
 * What an item does in a multi purpose bomb, on top of its TNT. Two of them add up.
 *
 * @param blast    how much stronger the explosion is
 * @param bomblets how many it scatters
 * @param fire     radius in which everything is on fire, in blocks
 * @param waste    radius in which the land dies, in blocks
 * @param clouds   how many clouds of chlorine it releases
 */
public record BombFiller(float blast, int bomblets, int fire, int waste, int clouds) {
    public static final BombFiller NOTHING = new BombFiller(0.0F, 0, 0, 0, 0);
    private static final Codec<Integer> COUNT = ExtraCodecs.intRange(0, 250);
    private static final Codec<Integer> RADIUS = ExtraCodecs.intRange(0, 32);
    public static final Codec<BombFiller> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.floatRange(0.0F, 50.0F).optionalFieldOf("blast", 0.0F).forGetter(BombFiller::blast),
        COUNT.optionalFieldOf("bomblets", 0).forGetter(BombFiller::bomblets),
        RADIUS.optionalFieldOf("fire", 0).forGetter(BombFiller::fire),
        RADIUS.optionalFieldOf("waste", 0).forGetter(BombFiller::waste),
        COUNT.optionalFieldOf("clouds", 0).forGetter(BombFiller::clouds)
    ).apply(instance, BombFiller::new));
    private static final float STRONG_BLAST = 2.5F;

    public BombFiller plus(BombFiller other) {
        return new BombFiller(blast + other.blast, bomblets + other.bomblets, fire + other.fire, waste + other.waste, clouds + other.clouds);
    }

    /** Which of the pictures on the screen of the bomb fits it best. */
    public int picture() {
        if (bomblets > 0) {
            return 2;
        }
        if (fire > 0) {
            return 3;
        }
        if (waste > 0) {
            return 4;
        }
        if (clouds > 0) {
            return 5;
        }
        return blast > STRONG_BLAST ? 1 : 0;
    }
}
