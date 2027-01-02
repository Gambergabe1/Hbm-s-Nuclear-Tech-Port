package com.hbm.config;

import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class HbmCommonConfig {
    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.IntValue NUCLEAR_CREEPER_FUSE_TICKS;
    private static final ModConfigSpec.IntValue NUCLEAR_CREEPER_EXPLOSION_RADIUS;
    private static final ModConfigSpec.IntValue NUCLEAR_CREEPER_HEAL_INTERVAL_TICKS;
    private static final ModConfigSpec.IntValue NUCLEAR_CREEPER_RADIATION_INTERVAL_TICKS;
    private static final ModConfigSpec.DoubleValue NUCLEAR_CREEPER_RADIATION_RADIUS;
    private static final ModConfigSpec.DoubleValue NUCLEAR_CREEPER_RADIATION_PER_PULSE;

    private static final ModConfigSpec.IntValue TAINTED_CREEPER_EXPLOSION_RADIUS;
    private static final ModConfigSpec.IntValue TAINTED_CREEPER_HEAL_INTERVAL_TICKS;
    private static final ModConfigSpec.IntValue TAINTED_CREEPER_RADIATION_INTERVAL_TICKS;
    private static final ModConfigSpec.DoubleValue TAINTED_CREEPER_RADIATION_RADIUS;
    private static final ModConfigSpec.DoubleValue TAINTED_CREEPER_RADIATION_PER_PULSE;

    public static final Visit MASK_MAN;
    public static final Visit FBI_RAIDS;
    public static final Visit ELEMENTALS;
    private static final ModConfigSpec.DoubleValue MASK_MAN_RADIATION;
    private static final ModConfigSpec.BooleanValue MASK_MAN_UNDERGROUND;
    private static final ModConfigSpec.IntValue RAID_SIZE;
    private static final ModConfigSpec.IntValue ELEMENTAL_COUNT;
    private static final ModConfigSpec.BooleanValue DUCK_KEY;

    private static final ModConfigSpec.BooleanValue METEOR_STRIKES;
    private static final ModConfigSpec.IntValue METEOR_INTERVAL;
    private static final ModConfigSpec.IntValue METEOR_SHOWER_INTERVAL;
    private static final ModConfigSpec.IntValue METEOR_SHOWER_DURATION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Common gameplay defaults already moved off the legacy 1.12 config path.").push("mobs");

        builder.comment("Config for the Neo nuclear creeper rewrite slice.").push("nuclear_creeper");
        NUCLEAR_CREEPER_FUSE_TICKS = builder.defineInRange("fuse_ticks", 75, 1, Short.MAX_VALUE);
        NUCLEAR_CREEPER_EXPLOSION_RADIUS = builder.defineInRange("explosion_radius", 10, 1, Byte.MAX_VALUE);
        NUCLEAR_CREEPER_HEAL_INTERVAL_TICKS = builder.defineInRange("heal_interval_ticks", 10, 1, 20 * 60);
        NUCLEAR_CREEPER_RADIATION_INTERVAL_TICKS = builder.defineInRange("radiation_interval_ticks", 20, 1, 20 * 60);
        NUCLEAR_CREEPER_RADIATION_RADIUS = builder.defineInRange("radiation_radius", 8.0D, 0.0D, 128.0D);
        NUCLEAR_CREEPER_RADIATION_PER_PULSE = builder.defineInRange("radiation_per_pulse", 6.0D, 0.0D, 1_000.0D);
        builder.pop();

        builder.comment("Config for the Neo tainted creeper rewrite slice.").push("tainted_creeper");
        TAINTED_CREEPER_EXPLOSION_RADIUS = builder.defineInRange("explosion_radius", 5, 1, Byte.MAX_VALUE);
        TAINTED_CREEPER_HEAL_INTERVAL_TICKS = builder.defineInRange("heal_interval_ticks", 10, 1, 20 * 60);
        TAINTED_CREEPER_RADIATION_INTERVAL_TICKS = builder.defineInRange("radiation_interval_ticks", 20, 1, 20 * 60);
        TAINTED_CREEPER_RADIATION_RADIUS = builder.defineInRange("radiation_radius", 4.0D, 0.0D, 128.0D);
        TAINTED_CREEPER_RADIATION_PER_PULSE = builder.defineInRange("radiation_per_pulse", 1.0D, 0.0D, 1_000.0D);
        builder.pop();

        builder.comment("Comes for players that have been exposed to radiation.").push("mask_man");
        MASK_MAN = Visit.define(builder, true, 3 * 60 * 60 * 20, 3);
        MASK_MAN_RADIATION = builder.comment("How much radiation a player needs to have for that.").defineInRange("radiation", 50.0D, 0.0D, 1000.0D);
        MASK_MAN_UNDERGROUND = builder.comment("Whether only those who hide below the surface are in danger.").define("underground", true);
        builder.pop();
        builder.comment("Agents that break into bases.").push("fbi_raids");
        FBI_RAIDS = Visit.define(builder, false, 30 * 60 * 60, 3);
        RAID_SIZE = builder.comment("How many of them come at once.").defineInRange("size", 15, 1, 100);
        builder.pop();
        builder.comment("What comes for those who have seen a reactor melt down, once for each time.").push("meltdown_elementals");
        ELEMENTALS = Visit.define(builder, true, 30 * 60 * 60, 2);
        ELEMENTAL_COUNT = builder.comment("How many of them come at once.").defineInRange("count", 10, 1, 100);
        builder.pop();
        DUCK_KEY = builder.comment("Whether every player can get a duck with the duck key, once.").define("duck_key", true);

        builder.pop();
        builder.comment("Meteors that come down near players in the overworld.").push("meteors");
        METEOR_STRIKES = builder.comment("Whether there are any, other than those somebody asks for.").define("strikes", true);
        METEOR_INTERVAL = builder.comment("How many ticks there are between meteors, on average.").defineInRange("interval", 20 * 60 * 180, 1, Integer.MAX_VALUE / 100);
        METEOR_SHOWER_INTERVAL = builder.comment("The same during a meteor shower.").defineInRange("shower_interval", 20 * 60 * 5, 1, Integer.MAX_VALUE);
        METEOR_SHOWER_DURATION = builder.comment("How many ticks a meteor shower lasts at most; with 0 there are none.").defineInRange("shower_duration", 6000, 0, Integer.MAX_VALUE);
        builder.pop();
        SPEC = builder.build();
    }

    private HbmCommonConfig() {
    }

    public static float maskManRadiation() {
        return MASK_MAN_RADIATION.get().floatValue();
    }

    public static boolean maskManUnderground() {
        return MASK_MAN_UNDERGROUND.get();
    }

    public static int raidSize() {
        return RAID_SIZE.get();
    }

    public static int elementalCount() {
        return ELEMENTAL_COUNT.get();
    }

    public static boolean duckKey() {
        return DUCK_KEY.get();
    }

    public static boolean meteorStrikes() {
        return METEOR_STRIKES.get();
    }

    public static int meteorInterval() {
        return METEOR_INTERVAL.get();
    }

    public static int meteorShowerInterval() {
        return METEOR_SHOWER_INTERVAL.get();
    }

    public static int meteorShowerDuration() {
        return METEOR_SHOWER_DURATION.get();
    }

    public static int nuclearCreeperFuseTicks() {
        return NUCLEAR_CREEPER_FUSE_TICKS.get();
    }

    public static int nuclearCreeperExplosionRadius() {
        return NUCLEAR_CREEPER_EXPLOSION_RADIUS.get();
    }

    public static int nuclearCreeperHealIntervalTicks() {
        return NUCLEAR_CREEPER_HEAL_INTERVAL_TICKS.get();
    }

    public static int nuclearCreeperRadiationIntervalTicks() {
        return NUCLEAR_CREEPER_RADIATION_INTERVAL_TICKS.get();
    }

    public static double nuclearCreeperRadiationRadius() {
        return NUCLEAR_CREEPER_RADIATION_RADIUS.get();
    }

    public static float nuclearCreeperRadiationPerPulse() {
        return NUCLEAR_CREEPER_RADIATION_PER_PULSE.get().floatValue();
    }

    public static int taintedCreeperExplosionRadius() {
        return TAINTED_CREEPER_EXPLOSION_RADIUS.get();
    }

    public static int taintedCreeperHealIntervalTicks() {
        return TAINTED_CREEPER_HEAL_INTERVAL_TICKS.get();
    }

    public static int taintedCreeperRadiationIntervalTicks() {
        return TAINTED_CREEPER_RADIATION_INTERVAL_TICKS.get();
    }

    public static double taintedCreeperRadiationRadius() {
        return TAINTED_CREEPER_RADIATION_RADIUS.get();
    }

    public static float taintedCreeperRadiationPerPulse() {
        return TAINTED_CREEPER_RADIATION_PER_PULSE.get().floatValue();
    }

    /** Something that may happen to a random player at regular times. */
    public record Visit(ModConfigSpec.BooleanValue enabled, ModConfigSpec.IntValue interval, ModConfigSpec.IntValue chance) {
        private static Visit define(ModConfigSpec.Builder builder, boolean enabled, int interval, int chance) {
            return new Visit(
                builder.define("enabled", enabled),
                builder.comment("How many ticks there are between attempts.").defineInRange("interval", interval, 1, Integer.MAX_VALUE),
                builder.comment("One in how many attempts is successful.").defineInRange("chance", chance, 1, Integer.MAX_VALUE)
            );
        }

        public boolean isDue(Level level) {
            return enabled.get() && level.getGameTime() % interval.get() == 0 && level.random.nextInt(chance.get()) == 0;
        }
    }
}
