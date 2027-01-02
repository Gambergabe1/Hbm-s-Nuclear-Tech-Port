package com.hbm.bomb;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** What a modular bomb can be filled with, from the weakest to the strongest; only the strongest one decides what happens. */
public enum Payload implements StringRepresentable {
    CONVENTIONAL("conventional", 150),
    NUCLEAR("nuclear", 250),
    THERMONUCLEAR("thermonuclear", 400),
    BALEFIRE("balefire", 750),
    /** Does nothing on its own, but adds to the fallout of the nuclear stages. */
    SALTED("salted", 200),
    SCHRABIDIUM("schrabidium", 500),
    SOLINIUM("solinium", 1000),
    EUPHEMIUM("euphemium", 20);

    public static final Codec<Payload> CODEC = StringRepresentable.fromEnum(Payload::values);

    private final String name;
    private final int defaultCap;

    Payload(String name, int defaultCap) {
        this.name = name;
        this.defaultCap = defaultCap;
    }

    /** The most of it that counts unless the config says something else. */
    public int defaultCap() {
        return defaultCap;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
