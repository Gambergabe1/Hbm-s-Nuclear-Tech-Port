package com.hbm.gun;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** What some bullets drop on whoever they hit. */
public enum FallingStructure implements StringRepresentable {
    BOXCAR, BUILDING, BOAT;

    public static final Codec<FallingStructure> CODEC = StringRepresentable.fromEnum(FallingStructure::values);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
