package com.hbm.client;

import com.hbm.satellite.Satellite;
import com.hbm.satellite.SoyuzSkin;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** The frequency of satellites and what controls them, and what a Soyuz looks like. */
public final class SatelliteTooltip {
    private SatelliteTooltip() {
    }

    public static void addTooltip(ItemTooltipEvent event) {
        if (Satellite.isChip(event.getItemStack())) {
            event.getToolTip().add(1, Component.translatable("desc.satellitefr", Satellite.frequency(event.getItemStack())));
        }
        SoyuzSkin skin = SoyuzSkin.of(event.getItemStack());
        if (skin != null) {
            event.getToolTip().add(1, Component.translatable("desc.soyuz.skin"));
            event.getToolTip().add(2, skin.label());
        }
    }
}
