package com.hbm.registry;

import com.hbm.HbmNuclearTech;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;

/** Advancements that no vanilla trigger can detect. */
public final class HbmAdvancements {
    private HbmAdvancements() {
    }

    /** Does nothing if a data pack has removed the advancement. */
    public static void award(ServerPlayer player, String name) {
        award(player, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, name));
    }

    public static void award(ServerPlayer player, ResourceLocation id) {
        AdvancementHolder advancement = player.server.getAdvancements().get(id);
        if (advancement != null) {
            for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
        }
    }

    /** For everyone who is there to see it. */
    public static void awardNearby(ServerLevel level, AABB area, String name) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area, EntitySelector.NO_SPECTATORS)) {
            award(player, name);
        }
    }
}
