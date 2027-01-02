package com.hbm.util;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.TextColor;

/** Colors as {@code "#FF8000"}, by the name of a text color or as a number. */
public final class ColorCodec {
    private static final Codec<Integer> TEXT = TextColor.CODEC.xmap(TextColor::getValue, TextColor::fromRgb);
    public static final Codec<Integer> RGB = Codec.withAlternative(TEXT, Codec.intRange(0, 0xFFFFFF));

    private ColorCodec() {
    }
}
