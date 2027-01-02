package com.hbm.darkfusion;

import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * What an item does as the heart of a dark fusion core.
 *
 * @param power how often it multiplies the sparks that are fired into it
 * @param heat  heat for each 10,000 sparks
 * @param fuel  mB of each fuel for the square root of the sparks
 */
public record DarkFusionCore(int power, float heat, float fuel) {
    static final Codec<Float> FACTOR = Codec.floatRange(0.0F, Float.MAX_VALUE);
    public static final Codec<DarkFusionCore> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.POSITIVE_INT.fieldOf("power").forGetter(DarkFusionCore::power),
        FACTOR.optionalFieldOf("heat", 1.0F).forGetter(DarkFusionCore::heat),
        FACTOR.optionalFieldOf("fuel", 1.0F).forGetter(DarkFusionCore::fuel)
    ).apply(instance, DarkFusionCore::new));

    /** Null if nothing can be fused with the item. */
    @Nullable
    public static DarkFusionCore of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.DFC_CORES);
    }
}
