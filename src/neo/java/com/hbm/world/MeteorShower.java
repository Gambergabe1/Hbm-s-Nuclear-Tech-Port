package com.hbm.world;

import com.hbm.armor.HbmArmorUtil;
import com.hbm.config.HbmCommonConfig;
import com.hbm.entity.projectile.MeteorEntity;
import com.hbm.registry.HbmAttachmentTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Every now and then, a meteor comes down near a player in the overworld, and sometimes there are many. */
public final class MeteorShower {
    /** How much rarer showers are than single meteors. */
    private static final int SHOWER_RARITY = 100;

    private MeteorShower() {
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || !HbmCommonConfig.meteorStrikes()) {
            return;
        }
        int remaining = level.getData(HbmAttachmentTypes.METEOR_SHOWER);
        if (level.random.nextInt(remaining > 0 ? HbmCommonConfig.meteorShowerInterval() : HbmCommonConfig.meteorInterval()) == 0) {
            strike(level);
        }
        if (remaining > 0) {
            level.setData(HbmAttachmentTypes.METEOR_SHOWER, remaining - 1);
        } else if (HbmCommonConfig.meteorShowerDuration() > 0 && level.random.nextInt(HbmCommonConfig.meteorInterval() * SHOWER_RARITY) == 0) {
            level.setData(HbmAttachmentTypes.METEOR_SHOWER, Math.round(HbmCommonConfig.meteorShowerDuration() * (0.75F + 0.25F * level.random.nextFloat())));
        }
    }

    private static void strike(ServerLevel level) {
        ServerPlayer player = level.getRandomPlayer();
        if (player != null && !HbmArmorUtil.hasInstalledMod(player, HbmItems.METEOR_CHARM.get())) {
            MeteorEntity.spawnNear(level, player.position(), HbmArmorUtil.hasInstalledMod(player, HbmItems.PROTECTION_CHARM.get()));
        }
    }
}
