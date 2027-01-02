package com.hbm.util;

import java.util.Locale;

/** Writes large numbers with a metric prefix. */
public final class ShortNumber {
    private static final String[] PREFIXES = {"", "k", "M", "G", "T", "P", "E", "Z", "Y"};

    private ShortNumber() {
    }

    public static String format(double number) {
        int prefix = 0;
        while (Math.abs(number) >= 1_000.0D && prefix < PREFIXES.length - 1) {
            number /= 1_000.0D;
            prefix++;
        }
        return String.format(Locale.ROOT, prefix == 0 ? "%.0f" : "%.2f", number) + PREFIXES[prefix];
    }
}
