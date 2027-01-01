package com.hbm.foundry;

import net.minecraft.nbt.CompoundTag;

/** The metal one can see pouring out of a block. The server tells clients when it starts, stops or changes. */
public final class MetalStream {
    /** Outlets pour in bursts, which should look like one stream. */
    private static final int LINGER = 10;

    private int color;
    private float length;
    private int ticksLeft;
    private boolean changed;

    public void pour(FoundryMaterial material, float length) {
        changed |= ticksLeft == 0 || color != material.moltenColor() || this.length != length;
        color = material.moltenColor();
        this.length = length;
        ticksLeft = LINGER;
    }

    /** @return whether clients have to hear about it */
    public boolean tick() {
        if (ticksLeft > 0 && --ticksLeft == 0) {
            changed = true;
        }
        boolean result = changed;
        changed = false;
        return result;
    }

    public boolean isPouring() {
        return ticksLeft > 0;
    }

    public int color() {
        return color;
    }

    public float length() {
        return length;
    }

    public void save(CompoundTag tag) {
        if (isPouring()) {
            tag.putInt("stream_color", color);
            tag.putFloat("stream_length", length);
        }
    }

    public void load(CompoundTag tag) {
        color = tag.getInt("stream_color");
        length = tag.getFloat("stream_length");
        ticksLeft = length > 0.0F ? LINGER : 0;
    }
}
