package com.hbm.reactor;

import com.hbm.registry.HbmFluids;

import net.neoforged.neoforge.fluids.FluidStack;

/** What a reactor turns its water into. Denser steam takes up less room, but more water. */
public enum SteamGrade {
    STEAM(HbmFluids.STEAM, 100),
    DENSE(HbmFluids.HOTSTEAM, 10),
    SUPER_DENSE(HbmFluids.SUPERHOTSTEAM, 1);

    private static final SteamGrade[] VALUES = values();

    private final HbmFluids.FluidEntry fluid;
    private final int perWater;

    SteamGrade(HbmFluids.FluidEntry fluid, int perWater) {
        this.fluid = fluid;
        this.perWater = perWater;
    }

    /** How much steam comes out of each unit of water. */
    public int perWater() {
        return perWater;
    }

    public int compression() {
        return STEAM.perWater / perWater;
    }

    public FluidStack stack(int amount) {
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid.source().get(), amount);
    }

    public SteamGrade next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public static SteamGrade byId(int id) {
        return VALUES[Math.floorMod(id, VALUES.length)];
    }
}
