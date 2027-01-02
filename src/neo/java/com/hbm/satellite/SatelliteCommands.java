package com.hbm.satellite;

import com.hbm.entity.effect.FallingSatelliteEntity;
import com.hbm.entity.effect.OrbitalStrikeEntity;
import com.hbm.item.SatelliteControllerItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** What satellites do when they are told coordinates. */
public final class SatelliteCommands {
    private SatelliteCommands() {
    }

    public static void execute(ServerPlayer player, SatelliteControllerItem.Kind controller, int frequency, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        Satellites.Orbiter orbiter = Satellites.get(level).at(frequency);
        Satellite satellite = orbiter == null ? null : orbiter.satellite();
        if (satellite == null || !level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }
        switch (controller) {
            case MAP -> satellite.strike().ifPresent(strike -> {
                if (level.isLoaded(pos) && orbiter.use(level, strike.cooldown())) {
                    OrbitalStrikeEntity.aimAt(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos), strike.radius());
                }
            });
            case COORDINATES -> {
                if (satellite.teleports()) {
                    if (Level.isInSpawnableBounds(pos)) {
                        teleport(level, player, pos);
                    }
                } else if (satellite.impact().isPresent()) {
                    Satellites.get(level).remove(frequency);
                    bringDown(level, pos, satellite.impact().get());
                }
            }
        }
    }

    private static void teleport(ServerLevel level, ServerPlayer player, BlockPos pos) {
        player.stopRiding();
        playTeleport(level, player);
        player.teleportTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        playTeleport(level, player);
    }

    private static void playTeleport(ServerLevel level, ServerPlayer player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void bringDown(ServerLevel level, BlockPos pos, Satellite.Impact impact) {
        impact.award().ifPresent(award -> award.give(level, Vec3.atBottomCenterOf(pos)));
        FallingSatelliteEntity.bringDown(level, pos.getX(), pos.getZ(), impact.radius());
        level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("chat.gerald.detonated").withStyle(ChatFormatting.YELLOW), false);
    }
}
