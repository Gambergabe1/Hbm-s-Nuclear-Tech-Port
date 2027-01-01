package com.hbm.foundry;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Molten metal is counted in parts of a nugget, so that wires and nuggets both come out even. */
public final class FoundryUnits {
    public static final int NUGGET = 8;
    public static final int INGOT = 9 * NUGGET;
    public static final int BLOCK = 9 * INGOT;

    private FoundryUnits() {
    }

    /** @param exact whether to give millibuckets instead of blocks, ingots and nuggets */
    public static Component format(int amount, boolean exact) {
        if (exact) {
            return Component.literal(amount * 2 + "mB");
        }
        MutableComponent text = Component.empty();
        int rest = append(text, amount, BLOCK, "block");
        rest = append(text, rest, INGOT, "ingot");
        rest = append(text, rest, NUGGET, "nugget");
        if (rest == 1) {
            append(text, rest, 1, "quantum");
        } else if (rest > 0) {
            separate(text).append(Component.translatable("matshape.quanta", rest));
        }
        return text;
    }

    private static int append(MutableComponent text, int amount, int unit, String name) {
        int count = amount / unit;
        if (count > 0) {
            separate(text).append(Component.translatable("matshape." + name + (count == 1 ? "" : "s"), count));
        }
        return amount % unit;
    }

    private static MutableComponent separate(MutableComponent text) {
        return text.getSiblings().isEmpty() ? text : text.append(" ");
    }
}
