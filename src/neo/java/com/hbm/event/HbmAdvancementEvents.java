package com.hbm.event;

import com.hbm.entity.mob.TaintedCreeperEntity;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmDamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Advancements for the way something has died. */
public final class HbmAdvancementEvents {
    private static final double WITNESS_RANGE = 50.0D;

    private HbmAdvancementEvents() {
    }

    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().is(HbmDamageTypes.RADIATION)) {
            HbmAdvancements.award(player, "achraddeath");
        } else if (event.getEntity() instanceof TaintedCreeperEntity creeper && event.getSource().is(HbmDamageTypes.BOXCAR)
            && creeper.level() instanceof ServerLevel level) {
            HbmAdvancements.awardNearby(level, creeper.getBoundingBox().inflate(WITNESS_RANGE), "bobhidden");
        }
    }
}
