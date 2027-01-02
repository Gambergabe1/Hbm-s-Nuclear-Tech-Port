package com.hbm.darkfusion;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * An item that focuses the beam of a stabilizer.
 *
 * @param durability how much it takes; each tick costs as much as the stabilizer's power level
 * @param field      factor for the strength of the field
 * @param drain      factor for the energy
 */
public record StabilizerLens(long durability, float field, float drain) {
    public static final Codec<StabilizerLens> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.LONG.validate(StabilizerLens::positive).fieldOf("durability").forGetter(StabilizerLens::durability),
        DarkFusionCore.FACTOR.optionalFieldOf("field", 1.0F).forGetter(StabilizerLens::field),
        DarkFusionCore.FACTOR.optionalFieldOf("drain", 1.0F).forGetter(StabilizerLens::drain)
    ).apply(instance, StabilizerLens::new));

    private static DataResult<Long> positive(long value) {
        return value > 0L ? DataResult.success(value) : DataResult.error(() -> "Value must be positive: " + value);
    }

    /** Null if the item is not a lens. */
    @Nullable
    public static StabilizerLens of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.DFC_LENSES);
    }

    public static long wear(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.LENS_WEAR, 0L);
    }

    /** Uses the lens up a little. Nothing is left of one that has had enough. */
    public void wearDown(ItemStack stack, int amount) {
        long wear = wear(stack) + amount;
        if (wear >= durability) {
            stack.shrink(1);
        } else {
            stack.set(HbmDataComponents.LENS_WEAR, wear);
        }
    }
}
