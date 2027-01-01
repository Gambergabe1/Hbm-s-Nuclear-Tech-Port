package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class HbmDataMaps {
    private static final Codec<Integer> TICKS = ExtraCodecs.POSITIVE_INT;

    /** How many ticks an item keeps the blast furnace running; {@code data/hbm/data_maps/item/blast_furnace_fuels.json}. */
    public static final DataMapType<Item, Integer> BLAST_FURNACE_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "blast_furnace_fuels"), Registries.ITEM, TICKS)
        .synced(TICKS, true)
        .build();

    private HbmDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(BLAST_FURNACE_FUELS);
    }

    public static int blastFurnaceFuel(ItemStack stack) {
        Integer ticks = stack.getItemHolder().getData(BLAST_FURNACE_FUELS);
        return ticks == null ? 0 : ticks;
    }
}
