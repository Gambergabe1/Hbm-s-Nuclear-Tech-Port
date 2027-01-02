package com.hbm.armor;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum HbmHazardClass implements StringRepresentable {
    PARTICLE_COARSE("hazard.particleCoarse"),
    PARTICLE_FINE("hazard.particleFine"),
    GAS_CHLORINE("hazard.gasChlorine"),
    GAS_MONOXIDE("hazard.gasMonoxide"),
    GAS_CORROSIVE("hazard.corrosive"),
    BACTERIA("hazard.bacteria"),
    NERVE_AGENT("hazard.nerveAgent"),
    RAD_GAS("hazard.radGas"),
    LIGHT("hazard.light"),
    SAND("hazard.sand");

    public static final Codec<HbmHazardClass> CODEC = StringRepresentable.fromEnum(HbmHazardClass::values);
    private final String translationKey;

    HbmHazardClass(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
