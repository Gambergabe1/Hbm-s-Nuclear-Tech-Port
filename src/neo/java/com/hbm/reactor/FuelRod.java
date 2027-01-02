package com.hbm.reactor;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * Something that a nuclear reactor burns; {@code data/hbm/data_maps/item/reactor_rods.json}.
 *
 * @param life     for how many ticks it lasts
 * @param heat     what it gives off in each of them
 * @param depleted what is left of it
 * @param contents what one gets when it is taken apart before it has been used
 */
public record FuelRod(int life, int heat, Item depleted, ItemStack contents) {
    public static final Codec<FuelRod> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.POSITIVE_INT.fieldOf("life").forGetter(FuelRod::life),
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("heat").forGetter(FuelRod::heat),
        BuiltInRegistries.ITEM.byNameCodec().fieldOf("depleted").forGetter(FuelRod::depleted),
        ItemStack.CODEC.optionalFieldOf("contents", ItemStack.EMPTY).forGetter(FuelRod::contents)
    ).apply(instance, FuelRod::new));

    /** Null if it is no fuel. */
    @Nullable
    public static FuelRod of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.REACTOR_RODS);
    }

    public static int used(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.REACTOR_ROD_USE, 0);
    }

    /** From 1 for a new one down to 0. */
    public static double remaining(ItemStack stack) {
        FuelRod rod = of(stack);
        return rod == null ? 1.0D : Math.clamp(1.0D - (double) used(stack) / rod.life, 0.0D, 1.0D);
    }
}
