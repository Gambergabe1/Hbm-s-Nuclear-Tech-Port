package com.hbm.config;

import com.hbm.bomb.Payload;
import java.util.EnumMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/** How large nuclear explosions are and how much time a server may spend on them. */
public final class BombConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue GADGET_RADIUS;
    public static final ModConfigSpec.IntValue BOY_RADIUS;
    public static final ModConfigSpec.IntValue MAN_RADIUS;
    public static final ModConfigSpec.IntValue MIKE_RADIUS;
    public static final ModConfigSpec.IntValue TSAR_RADIUS;
    public static final ModConfigSpec.IntValue PROTOTYPE_RADIUS;
    public static final ModConfigSpec.IntValue FLEIJA_RADIUS;
    public static final ModConfigSpec.IntValue SOLINIUM_RADIUS;
    public static final ModConfigSpec.IntValue N2_RADIUS;
    public static final ModConfigSpec.IntValue CHARGE_RADIUS;
    public static final ModConfigSpec.IntValue BALEFIRE_BOMB_RADIUS;

    private static final Map<Payload, ModConfigSpec.IntValue> MODULAR_CAPS = new EnumMap<>(Payload.class);
    private static final ModConfigSpec.IntValue BLAST_TIME;
    private static final ModConfigSpec.IntValue FALLOUT_TIME;
    private static final ModConfigSpec.IntValue FALLOUT_RANGE;
    private static final ModConfigSpec.BooleanValue FALLOUT_ENABLED;
    private static final ModConfigSpec.BooleanValue FLOOD_CRATERS;
    private static final ModConfigSpec.BooleanValue VOLATILE_ITEMS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Radius of each bomb in blocks.").push("radius");
        GADGET_RADIUS = radius(builder, "gadget", 150);
        BOY_RADIUS = radius(builder, "little_boy", 120);
        MAN_RADIUS = radius(builder, "fat_man", 175);
        MIKE_RADIUS = radius(builder, "ivy_mike", 250);
        TSAR_RADIUS = radius(builder, "tsar_bomba", 500);
        PROTOTYPE_RADIUS = radius(builder, "prototype", 150);
        FLEIJA_RADIUS = radius(builder, "fleija", 50);
        SOLINIUM_RADIUS = radius(builder, "blue_rinse", 150);
        N2_RADIUS = radius(builder, "n2_mine", 200);
        CHARGE_RADIUS = radius(builder, "nuclear_charge", 100);
        BALEFIRE_BOMB_RADIUS = radius(builder, "balefire_bomb", 250);
        builder.pop();
        builder.comment("The most of each payload that counts in a modular bomb.").push("modular_bomb");
        for (Payload payload : Payload.values()) {
            MODULAR_CAPS.put(payload, builder.defineInRange(payload.getSerializedName(), payload.defaultCap(), 1, 1000));
        }
        builder.pop();
        builder.push("explosions");
        BLAST_TIME = builder
            .comment("Milliseconds per tick that an explosion may spend on its crater.")
            .defineInRange("blast_time", 40, 1, 1000);
        FALLOUT_TIME = builder
            .comment("Milliseconds per tick that fallout may spend on contaminating the land.")
            .defineInRange("fallout_time", 20, 1, 1000);
        FALLOUT_RANGE = builder
            .comment("Reach of the fallout in percent.")
            .defineInRange("fallout_range", 100, 0, 1000);
        FALLOUT_ENABLED = builder
            .comment("Whether nuclear explosions leave radiation and contaminated land behind.")
            .define("fallout_enabled", true);
        FLOOD_CRATERS = builder
            .comment("Whether craters in wet biomes fill up with water.")
            .define("flood_craters", true);
        VOLATILE_ITEMS = builder
            .comment("Whether singularities and antimatter go off when they are dropped.")
            .define("volatile_items", true);
        builder.pop();
        SPEC = builder.build();
    }

    private BombConfig() {
    }

    private static ModConfigSpec.IntValue radius(ModConfigSpec.Builder builder, String name, int radius) {
        return builder.defineInRange(name, radius, 1, 1000);
    }

    public static int modularCap(Payload payload) {
        return MODULAR_CAPS.get(payload).get();
    }

    public static boolean volatileItems() {
        return VOLATILE_ITEMS.get();
    }

    public static int blastTime() {
        return BLAST_TIME.get();
    }

    public static int falloutTime() {
        return FALLOUT_TIME.get();
    }

    public static float falloutRange() {
        return FALLOUT_RANGE.get() * 0.01F;
    }

    public static boolean falloutEnabled() {
        return FALLOUT_ENABLED.get();
    }

    public static boolean floodCraters() {
        return FLOOD_CRATERS.get();
    }
}
