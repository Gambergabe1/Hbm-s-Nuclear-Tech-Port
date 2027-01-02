package com.hbm.gun;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** Tells where the last player it has hit is. */
public final class DartGunItem extends GunItem {
    public DartGunItem(Properties properties) {
        super(properties);
    }

    public static void track(ServerPlayer shooter, ServerPlayer victim) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = shooter.getItemInHand(hand);
            if (stack.getItem() instanceof DartGunItem) {
                stack.set(HbmDataComponents.TRACKED_PLAYER, victim.getUUID());
                shooter.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer) {
            player.sendSystemMessage(locate(player, stack.get(HbmDataComponents.TRACKED_PLAYER)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static Component locate(Player player, UUID id) {
        ServerPlayer target = id == null ? null : player.getServer().getPlayerList().getPlayer(id);
        if (target == null) {
            return Component.translatable("message.hbm.dart_gun.no_target").withStyle(ChatFormatting.RED);
        }
        BlockPos pos = target.blockPosition();
        Component dimension = Component.literal(target.level().dimension().location().toString());
        return (target.level() == player.level()
            ? Component.translatable("message.hbm.dart_gun.target", target.getDisplayName(), dimension, pos.getX(), pos.getY(), pos.getZ(), (int) target.distanceTo(player))
            : Component.translatable("message.hbm.dart_gun.target_elsewhere", target.getDisplayName(), dimension, pos.getX(), pos.getY(), pos.getZ())
        ).withStyle(ChatFormatting.YELLOW);
    }
}
