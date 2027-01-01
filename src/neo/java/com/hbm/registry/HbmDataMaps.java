package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.jetbrains.annotations.Nullable;

public final class HbmDataMaps {
    private static final Codec<Integer> TICKS = ExtraCodecs.POSITIVE_INT;
    private static final Codec<Integer> ENERGY = ExtraCodecs.POSITIVE_INT;

    /** How many ticks an item keeps the blast furnace running; {@code data/hbm/data_maps/item/blast_furnace_fuels.json}. */
    public static final DataMapType<Item, Integer> BLAST_FURNACE_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "blast_furnace_fuels"), Registries.ITEM, TICKS)
        .synced(TICKS, true)
        .build();

    /** How a firebox burns an item, compared to a furnace; items without an entry burn as in one. */
    public record FireboxFuel(float time, float heat) {
        private static final FireboxFuel DEFAULT = new FireboxFuel(1.0F, 1.0F);
        private static final Codec<FireboxFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("time", 1.0F).forGetter(FireboxFuel::time),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("heat", 1.0F).forGetter(FireboxFuel::heat)
        ).apply(instance, FireboxFuel::new));
    }

    /** {@code data/hbm/data_maps/item/firebox_fuels.json}. */
    public static final DataMapType<Item, FireboxFuel> FIREBOX_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "firebox_fuels"), Registries.ITEM, FireboxFuel.CODEC)
        .synced(FireboxFuel.CODEC, true)
        .build();

    /** What a gas flare makes out of a fluid, in HE per mB, and a fluid burner, in TU per mB; {@code data/hbm/data_maps/fluid/flare_fuels.json}. */
    public static final DataMapType<Fluid, Integer> FLARE_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "flare_fuels"), Registries.FLUID, ENERGY)
        .synced(ENERGY, true)
        .build();

    /**
     * What makes an item a mold.
     *
     * @param capacity how much metal it takes
     * @param large    whether it goes into the full size basin instead of the shallow one
     */
    public record Mold(int capacity, boolean large) {
        private static final Codec<Mold> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(Mold::capacity),
            Codec.BOOL.optionalFieldOf("large", false).forGetter(Mold::large)
        ).apply(instance, Mold::new));
    }

    /** {@code data/hbm/data_maps/item/molds.json}. */
    public static final DataMapType<Item, Mold> MOLDS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "molds"), Registries.ITEM, Mold.CODEC)
        .synced(Mold.CODEC, true)
        .build();

    private HbmDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(BLAST_FURNACE_FUELS);
        event.register(FLARE_FUELS);
        event.register(FIREBOX_FUELS);
        event.register(MOLDS);
    }

    public static int flareFuel(FluidStack fluid) {
        Integer energy = fluid.getFluidHolder().getData(FLARE_FUELS);
        return energy == null ? 0 : energy;
    }

    public static FireboxFuel fireboxFuel(ItemStack stack) {
        FireboxFuel fuel = stack.getItemHolder().getData(FIREBOX_FUELS);
        return fuel == null ? FireboxFuel.DEFAULT : fuel;
    }

    /** How long an item burns in a firebox, in ticks. */
    public static int fireboxBurnTime(ItemStack stack) {
        return stack.isEmpty() ? 0 : (int) (stack.getBurnTime(null) * fireboxFuel(stack).time());
    }

    /** Null if the item is not a mold. */
    @Nullable
    public static Mold mold(ItemStack stack) {
        return stack.getItemHolder().getData(MOLDS);
    }

    public static int blastFurnaceFuel(ItemStack stack) {
        Integer ticks = stack.getItemHolder().getData(BLAST_FURNACE_FUELS);
        return ticks == null ? 0 : ticks;
    }
}
