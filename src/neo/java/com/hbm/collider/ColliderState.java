package com.hbm.collider;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** What a particle accelerator is doing or how its last run ended. */
public enum ColliderState {
    IDLE(0x8080FF),
    PROGRESS(0xFFFF00),
    ANALYSIS(0xFFFF00),
    NORESULT_TOO_SLOW(0xFF8000),
    NORESULT_WRONG_INGREDIENT(0xFF8000),
    NORESULT_WRONG_MODE(0xFF8000),
    SUCCESS(0x00FF00),
    ERROR_NO_CHARGE(0xFF0000),
    ERROR_NO_ANALYSIS(0xFF0000),
    ERROR_OBSTRUCTED_CHANNEL(0xFF0000),
    ERROR_EXPECTED_COIL(0xFF0000),
    ERROR_MALFORMED_SEGMENT(0xFF0000),
    ERROR_ANALYSIS_TOO_LONG(0xFF0000),
    ERROR_ANALYSIS_TOO_SHORT(0xFF0000),
    ERROR_DIODE_COLLISION(0xFF0000),
    ERROR_BRANCHING_TURN(0xFF0000);

    private final int color;

    ColliderState(int color) {
        this.color = color;
    }

    public static ColliderState byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : IDLE;
    }

    public int color() {
        return color;
    }

    /** Whether the particle hit something, so that it matters where it was. */
    public boolean isError() {
        return ordinal() >= ERROR_NO_CHARGE.ordinal();
    }

    public boolean isWithoutResult() {
        return color == NORESULT_TOO_SLOW.color;
    }

    public Component message() {
        return Component.translatable("hadron." + name().toLowerCase(Locale.ROOT));
    }
}
