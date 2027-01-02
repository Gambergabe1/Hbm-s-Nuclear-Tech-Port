package com.hbm.world;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.config.HbmCommonConfig;
import com.hbm.entity.mob.RadiationBeastEntity;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.function.Consumer;

import javax.annotation.Nullable;

/** Who comes for the players from time to time: the mask man, the FBI, and what rises from a reactor that has melted down. */
public final class Visitors {
    private static final double MASK_MAN_SPREAD = 20.0D;
    /** How far below the surface the mask man looks for victims. */
    private static final int UNDERGROUND = 3;
    private static final double GROUP_DISTANCE = 32.0D;
    private static final double AGENT_SPREAD = 5.0D;
    private static final double MELTDOWN_RANGE = 100.0D;

    private Visitors() {
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimensionType().natural() || level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (HbmCommonConfig.MASK_MAN.isDue(level) && level.getRandomPlayer() instanceof ServerPlayer player) {
            sendMaskMan(level, player);
        }
        if (HbmCommonConfig.FBI_RAIDS.isDue(level) && level.getRandomPlayer() instanceof ServerPlayer player) {
            raid(level, player);
        }
        if (HbmCommonConfig.ELEMENTALS.isDue(level) && level.getRandomPlayer() instanceof ServerPlayer player && HbmAttachmentAccess.player(player).isMarkedByMeltdown()) {
            HbmAttachmentAccess.player(player).setMarkedByMeltdown(false);
            sendElementals(level, player);
        }
    }

    /** Whoever was close to one will be visited by what is left of it. */
    public static void markWitnesses(ServerLevel level, BlockPos reactor) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(reactor).inflate(MELTDOWN_RANGE))) {
            HbmAttachmentAccess.player(player).setMarkedByMeltdown(true);
        }
    }

    private static void sendMaskMan(ServerLevel level, ServerPlayer player) {
        boolean underground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, player.getBlockX(), player.getBlockZ()) > player.getY() + UNDERGROUND;
        if (player.isSpectator() || HbmAttachmentAccess.living(player).getRads() < HbmCommonConfig.maskManRadiation() || !underground && HbmCommonConfig.maskManUnderground()) {
            return;
        }
        player.sendSystemMessage(Component.translatable("chat.maskman").withStyle(ChatFormatting.RED));
        spawn(level, HbmEntityTypes.ENTITY_MASK_MAN.get(), player.position(), MASK_MAN_SPREAD, null);
    }

    private static void raid(ServerLevel level, ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("chat.raid").withStyle(ChatFormatting.RED));
        Vec3 from = around(level, player);
        for (int i = 0; i < HbmCommonConfig.raidSize(); i++) {
            spawn(level, HbmEntityTypes.ENTITY_NTM_FBI.get(), from, AGENT_SPREAD, null);
        }
    }

    private static void sendElementals(ServerLevel level, ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("chat.elementals").withStyle(ChatFormatting.YELLOW));
        for (int i = 0; i < HbmCommonConfig.elementalCount(); i++) {
            spawn(level, HbmEntityTypes.ENTITY_NTM_RADIATION_BLAZE.get(), around(level, player), 1.0D, i == 0 ? RadiationBeastEntity::lead : null);
        }
    }

    private static Vec3 around(ServerLevel level, ServerPlayer player) {
        float angle = level.random.nextFloat() * Mth.TWO_PI;
        return player.position().add(Mth.cos(angle) * GROUP_DISTANCE, 0.0D, Mth.sin(angle) * GROUP_DISTANCE);
    }

    /** On the surface. */
    private static <T extends Mob> void spawn(ServerLevel level, EntityType<T> type, Vec3 center, double spread, @Nullable Consumer<T> preparation) {
        T mob = type.create(level);
        if (mob == null) {
            return;
        }
        double x = center.x + level.random.nextGaussian() * spread;
        double z = center.z + level.random.nextGaussian() * spread;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
        mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
        if (preparation != null) {
            preparation.accept(mob);
        }
        level.addFreshEntity(mob);
    }
}
