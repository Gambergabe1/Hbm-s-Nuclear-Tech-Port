package com.hbm.entity.mob;

import com.hbm.registry.HbmAdvancements;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;

/** Has a bar that shows its health to everybody who can see it. Only for living entities. */
public interface Boss {
    /** Null for what belongs to a boss without being one. */
    @Nullable
    ServerBossEvent bar();

    /** For everybody who was there. */
    default void reward(ServerLevel level, String advancement, ItemLike coin, double range) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, ((LivingEntity) this).getBoundingBox().inflate(range))) {
            HbmAdvancements.award(player, advancement);
            ItemStack stack = new ItemStack(coin);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }

    static void onTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Boss boss && event.getEntity() instanceof LivingEntity entity && boss.bar() instanceof ServerBossEvent bar && !entity.level().isClientSide) {
            bar.setProgress(entity.getHealth() / entity.getMaxHealth());
            bar.setName(entity.getDisplayName());
        }
    }

    static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Boss boss && boss.bar() instanceof ServerBossEvent bar && event.getEntity() instanceof ServerPlayer player) {
            bar.addPlayer(player);
        }
    }

    static void onStopTracking(PlayerEvent.StopTracking event) {
        if (event.getTarget() instanceof Boss boss && boss.bar() instanceof ServerBossEvent bar && event.getEntity() instanceof ServerPlayer player) {
            bar.removePlayer(player);
        }
    }
}
