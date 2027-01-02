package com.hbm.watz;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * What an item does in a Watz reactor; {@code data/hbm/data_maps/item/watz_fuels.json}. Fuels have a reaction, and
 * absorbers an absorption.
 *
 * @param yield       how much flux it can give off or take in until it is used up
 * @param passiveFlux what it gives off by itself
 * @param heatPerFlux how much heat comes with each unit of flux it gives off, in TU
 * @param mudPerFlux  how much mud comes with it, in mB
 * @param reaction    how much flux it gives off, depending on the flux around it
 * @param heatDivisor what the reaction is divided by, depending on the heat of the reactor
 * @param absorption  how much flux it turns into heat, depending on the flux around it
 * @param depleted    what is left of it
 */
public record WatzFuel(
    double yield, double passiveFlux, double heatPerFlux, double mudPerFlux, Optional<FluxCurve> reaction, Optional<FluxCurve> heatDivisor,
    Optional<FluxCurve> absorption, Item depleted
) {
    private static final double DEFAULT_YIELD = 500_000_000.0D;
    private static final Codec<Double> AMOUNT = Codec.doubleRange(0.0D, Double.MAX_VALUE);

    public static final Codec<WatzFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.doubleRange(1.0D, Double.MAX_VALUE).optionalFieldOf("yield", DEFAULT_YIELD).forGetter(WatzFuel::yield),
        AMOUNT.optionalFieldOf("passive_flux", 0.0D).forGetter(WatzFuel::passiveFlux),
        AMOUNT.optionalFieldOf("heat_per_flux", 0.0D).forGetter(WatzFuel::heatPerFlux),
        AMOUNT.optionalFieldOf("mud_per_flux", 0.0D).forGetter(WatzFuel::mudPerFlux),
        FluxCurve.CODEC.optionalFieldOf("reaction").forGetter(WatzFuel::reaction),
        FluxCurve.CODEC.optionalFieldOf("heat_divisor").forGetter(WatzFuel::heatDivisor),
        FluxCurve.CODEC.optionalFieldOf("absorption").forGetter(WatzFuel::absorption),
        BuiltInRegistries.ITEM.byNameCodec().fieldOf("depleted").forGetter(WatzFuel::depleted)
    ).apply(instance, WatzFuel::new));

    /** Null if the item has no place in a Watz reactor. */
    @Nullable
    public static WatzFuel of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.WATZ_FUELS);
    }

    public static double used(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.WATZ_FLUX_USED, 0.0D);
    }

    public static void use(ItemStack stack, double flux) {
        stack.set(HbmDataComponents.WATZ_FLUX_USED, used(stack) + flux);
    }

    public boolean isUsedUp(ItemStack stack) {
        return used(stack) >= yield;
    }

    /** From 0 for a new one to 1. */
    public double depletion(ItemStack stack) {
        return Math.clamp(used(stack) / yield, 0.0D, 1.0D);
    }

    public double reactionAt(double flux, int heat) {
        return reaction.map(curve -> Math.max(0.0D, curve.at(flux)) / Math.max(1.0E-6D, heatDivisor.map(divisor -> divisor.at(heat)).orElse(1.0D))).orElse(0.0D);
    }

    public double absorptionAt(double flux) {
        return absorption.map(curve -> Math.max(0.0D, curve.at(flux))).orElse(0.0D);
    }
}
