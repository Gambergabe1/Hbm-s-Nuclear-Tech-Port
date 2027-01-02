package com.hbm.machine;


import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

import io.netty.buffer.ByteBuf;

/** The kinds of light a free electron laser can make, from the weakest to the strongest. */
public enum Wavelength implements StringRepresentable {
    NONE("none", 0, 0, ChatFormatting.WHITE),
    RADIO("radio", 0x3E8010, 0x80FF00, ChatFormatting.YELLOW),
    MICRO("micro", 0x804010, 0xFF8000, ChatFormatting.GOLD),
    INFRARED("ir", 0x802010, 0xFE2010, ChatFormatting.RED),
    VISIBLE("visible", 0, 0, ChatFormatting.GREEN),
    ULTRAVIOLET("uv", 0x801080, 0xFF00FF, ChatFormatting.LIGHT_PURPLE),
    XRAY("xray", 0x108080, 0x00FFFF, ChatFormatting.DARK_AQUA),
    GAMMA("gamma", 0x108010, 0x00FF00, ChatFormatting.DARK_GREEN),
    DIGAMMA("drx", 0x801010, 0xFF0000, ChatFormatting.DARK_RED);

    public static final StringRepresentable.EnumCodec<Wavelength> CODEC = StringRepresentable.fromEnum(Wavelength::values);
    public static final StreamCodec<ByteBuf, Wavelength> STREAM_CODEC =
        ByteBufCodecs.idMapper(ByIdMap.continuous(Wavelength::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Wavelength::ordinal);

    private final String name;
    private final int beamColor;
    private final int screenColor;
    private final ChatFormatting textColor;

    Wavelength(String name, int beamColor, int screenColor, ChatFormatting textColor) {
        this.name = name;
        this.beamColor = beamColor;
        this.screenColor = screenColor;
        this.textColor = textColor;
    }

    public static Wavelength byIndex(int index) {
        return values()[Mth.clamp(index, 0, values().length - 1)];
    }

    /** The colour of the beam in the world. Visible light runs through the rainbow. */
    public int beamColor(long gameTime) {
        return beamColor != 0 ? beamColor : Mth.hsvToRgb(gameTime % 2_000L / 2_000.0F, 0.5F, 0.1F);
    }

    /** The colour of the beam in the windows of the machines. */
    public int screenColor(long gameTime) {
        return screenColor != 0 ? screenColor : Mth.hsvToRgb(gameTime % 50L / 50.0F, 0.5F, 1.0F);
    }

    public Component displayName() {
        return Component.translatable("wavelengths.name." + name).withStyle(textColor);
    }

    public Component description() {
        return displayName().copy().append(" - ").append(Component.translatable("wavelengths.waveRange." + name)).withStyle(textColor);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
