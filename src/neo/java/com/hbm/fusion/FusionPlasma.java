package com.hbm.fusion;

import com.hbm.registry.HbmDataMaps;
import com.hbm.util.ColorCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * What a plasma does in a fusion reactor. How hot it is comes from the fluid itself.
 *
 * @param steam         mB of steam that each mB of plasma makes out of ten times as much water
 * @param breedingLevel breeding recipes that need more heat do not run
 * @param byproduct     what it leaves behind now and then
 * @param byproductTime how many ticks that takes on average
 * @param color         how it glows
 */
public record FusionPlasma(int steam, int breedingLevel, Optional<ItemStack> byproduct, int byproductTime, int color) {
    public static final Codec<FusionPlasma> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("steam").forGetter(FusionPlasma::steam),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("breeding_level", 0).forGetter(FusionPlasma::breedingLevel),
        ItemStack.CODEC.optionalFieldOf("byproduct").forGetter(FusionPlasma::byproduct),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("byproduct_time", 1_200).forGetter(FusionPlasma::byproductTime),
        ColorCodec.RGB.optionalFieldOf("color", 0xFFFFFF).forGetter(FusionPlasma::color)
    ).apply(instance, FusionPlasma::new));

    /** Null if the reactor has no use for the fluid. */
    @Nullable
    public static FusionPlasma of(FluidStack fluid) {
        return fluid.getFluidHolder().getData(HbmDataMaps.FUSION_PLASMAS);
    }

    /** In °C. */
    public static int temperature(FluidStack fluid) {
        return fluid.getFluidType().getTemperature(fluid) - 273;
    }
}
