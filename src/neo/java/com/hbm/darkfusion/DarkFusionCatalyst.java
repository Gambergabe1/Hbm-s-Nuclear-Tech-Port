package com.hbm.darkfusion;

import com.hbm.registry.HbmDataMaps;
import com.hbm.util.ColorCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * What an item does as a catalyst of a dark fusion core, which needs two. Their factors are multiplied.
 *
 * @param color      how the fusion glows
 * @param powerBonus sparks that come out on top of the rest
 * @param power      factor for the sparks that come out
 * @param heat       factor for the heat
 * @param fuel       factor for the fuel that is used
 */
public record DarkFusionCatalyst(int color, long powerBonus, float power, float heat, float fuel) {
    public static final Codec<DarkFusionCatalyst> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ColorCodec.RGB.optionalFieldOf("color", 0xFFFFFF).forGetter(DarkFusionCatalyst::color),
        Codec.LONG.optionalFieldOf("power_bonus", 0L).forGetter(DarkFusionCatalyst::powerBonus),
        DarkFusionCore.FACTOR.optionalFieldOf("power", 1.0F).forGetter(DarkFusionCatalyst::power),
        DarkFusionCore.FACTOR.optionalFieldOf("heat", 1.0F).forGetter(DarkFusionCatalyst::heat),
        DarkFusionCore.FACTOR.optionalFieldOf("fuel", 1.0F).forGetter(DarkFusionCatalyst::fuel)
    ).apply(instance, DarkFusionCatalyst::new));

    /** Null if the item is not a catalyst. */
    @Nullable
    public static DarkFusionCatalyst of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.DFC_CATALYSTS);
    }

    /** What two catalysts do together. */
    public DarkFusionCatalyst with(DarkFusionCatalyst other) {
        return new DarkFusionCatalyst(
            FastColor.ARGB32.average(0xFF000000 | color, 0xFF000000 | other.color) & 0xFFFFFF,
            powerBonus + other.powerBonus, power * other.power, heat * other.heat, fuel * other.fuel
        );
    }
}
