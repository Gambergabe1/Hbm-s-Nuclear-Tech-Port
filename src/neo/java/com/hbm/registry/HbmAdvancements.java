package com.hbm.registry;

import com.hbm.HbmNuclearTech;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Advancements that no vanilla trigger can detect. */
public final class HbmAdvancements {
    private HbmAdvancements() {
    }

    /** Does nothing if a data pack has removed the advancement. */
    public static void award(ServerPlayer player, String name) {
        AdvancementHolder advancement = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, name));
        if (advancement != null) {
            for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
        }
    }
}
