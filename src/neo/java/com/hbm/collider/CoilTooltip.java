package com.hbm.collider;

import com.hbm.registry.HbmDataMaps;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Shows how strong the coils of a particle accelerator are. */
public final class CoilTooltip {
    private CoilTooltip() {
    }

    @SuppressWarnings("deprecation")
    public static void addTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() instanceof BlockItem item) {
            Integer strength = item.getBlock().builtInRegistryHolder().getData(HbmDataMaps.COLLIDER_COILS);
            if (strength != null) {
                event.getToolTip().add(Component.translatable("info.coil").append(": " + strength).withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
