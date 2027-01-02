package com.hbm.menu;

import net.minecraft.world.inventory.ContainerData;

import java.util.function.LongSupplier;

/** Sends numbers that are too large for a single menu value. Each one travels as four shorts. */
public final class LongData implements ContainerData {
    private static final int PIECES = 4;

    private final LongSupplier[] sources;
    private final long[] received;

    private LongData(LongSupplier[] sources, int count) {
        this.sources = sources;
        received = new long[count];
    }

    public static LongData sending(LongSupplier... sources) {
        return new LongData(sources, sources.length);
    }

    /** For the client, which waits for the numbers. */
    public static LongData receiving(int count) {
        return new LongData(new LongSupplier[0], count);
    }

    public long getLong(int number) {
        return number < sources.length ? sources[number].getAsLong() : received[number];
    }

    @Override
    public int get(int index) {
        return (int) (getLong(index / PIECES) >>> Short.SIZE * (index % PIECES)) & 0xFFFF;
    }

    @Override
    public void set(int index, int value) {
        int shift = Short.SIZE * (index % PIECES);
        received[index / PIECES] = received[index / PIECES] & ~(0xFFFFL << shift) | (value & 0xFFFFL) << shift;
    }

    @Override
    public int getCount() {
        return received.length * PIECES;
    }
}
