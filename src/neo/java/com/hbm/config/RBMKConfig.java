package com.hbm.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The 1.12.2 "RBMK dials", which were game rules, as a per-world server config with the same defaults. */
public final class RBMKConfig {
    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.DoubleValue PASSIVE_COOLING;
    private static final ModConfigSpec.DoubleValue COLUMN_HEAT_FLOW;
    private static final ModConfigSpec.DoubleValue FUEL_DIFFUSION;
    private static final ModConfigSpec.DoubleValue HEAT_PROVISION;
    private static final ModConfigSpec.DoubleValue BOILER_HEAT_CONSUMPTION;
    private static final ModConfigSpec.DoubleValue CONTROL_SPEED;
    private static final ModConfigSpec.DoubleValue REACTIVITY;
    private static final ModConfigSpec.DoubleValue SURGE;
    private static final ModConfigSpec.DoubleValue OUTGASSER;
    private static final ModConfigSpec.IntValue FLUX_RANGE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("rbmk");
        PASSIVE_COOLING = builder.comment("Heat every column loses per tick.")
            .defineInRange("passive_cooling", 1.0D, 0.0D, 1_000.0D);
        COLUMN_HEAT_FLOW = builder.comment("How quickly neighbouring columns equalize their heat. 1 is instant.")
            .defineInRange("column_heat_flow", 0.2D, 0.0D, 1.0D);
        FUEL_DIFFUSION = builder.comment("Multiplier for how quickly fuel cores heat their hull.")
            .defineInRange("fuel_diffusion_modifier", 1.0D, 0.0D, 1_000.0D);
        HEAT_PROVISION = builder.comment("How quickly fuel hulls and their column equalize their heat. 1 is instant.")
            .defineInRange("fuel_heat_provision", 0.2D, 0.0D, 1.0D);
        BOILER_HEAT_CONSUMPTION = builder.comment("Heat used per mB of water boiled.")
            .defineInRange("boiler_heat_consumption", 0.1D, 0.0001D, 1_000.0D);
        CONTROL_SPEED = builder.comment("Multiplier for how quickly control rods move.")
            .defineInRange("control_speed_modifier", 1.0D, 0.0D, 1_000.0D);
        REACTIVITY = builder.comment("Multiplier for the flux fuel rods emit.")
            .defineInRange("reactivity_modifier", 1.0D, 0.0D, 1_000.0D);
        SURGE = builder.comment("Multiplier for the power surge caused by inserting control rods.")
            .defineInRange("control_surge_modifier", 1.0D, 0.0D, 1_000.0D);
        FLUX_RANGE = builder.comment("How many columns flux travels from a fuel rod.")
            .defineInRange("flux_range", 5, 1, 100);
        OUTGASSER = builder.comment("Multiplier for the flux that irradiation channels absorb.")
            .defineInRange("outgasser_modifier", 1.0D, 0.0D, 1_000.0D);
        builder.pop();
        SPEC = builder.build();
    }

    private RBMKConfig() {
    }

    public static double passiveCooling() {
        return PASSIVE_COOLING.get();
    }

    public static double columnHeatFlow() {
        return COLUMN_HEAT_FLOW.get();
    }

    public static double fuelDiffusionModifier() {
        return FUEL_DIFFUSION.get();
    }

    public static double fuelHeatProvision() {
        return HEAT_PROVISION.get();
    }

    public static double boilerHeatConsumption() {
        return BOILER_HEAT_CONSUMPTION.get();
    }

    public static double controlSpeedModifier() {
        return CONTROL_SPEED.get();
    }

    public static double reactivityModifier() {
        return REACTIVITY.get();
    }

    public static double surgeModifier() {
        return SURGE.get();
    }

    public static double outgasserModifier() {
        return OUTGASSER.get();
    }

    public static int fluxRange() {
        return FLUX_RANGE.get();
    }
}
