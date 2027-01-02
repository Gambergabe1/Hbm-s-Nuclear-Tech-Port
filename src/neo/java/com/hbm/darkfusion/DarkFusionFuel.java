package com.hbm.darkfusion;

import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

/**
 * A fluid that a dark fusion core can burn. It always burns two different ones.
 *
 * @param efficiency factor for the sparks that come out
 */
public record DarkFusionFuel(float efficiency) {
    public static final Codec<DarkFusionFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        DarkFusionCore.FACTOR.optionalFieldOf("efficiency", 1.0F).forGetter(DarkFusionFuel::efficiency)
    ).apply(instance, DarkFusionFuel::new));

    /** Null if the core has no use for the fluid. */
    @Nullable
    public static DarkFusionFuel of(FluidStack fluid) {
        return fluid.getFluidHolder().getData(HbmDataMaps.DFC_FUELS);
    }

    public int percent() {
        return Math.round(efficiency * 100.0F);
    }
}
