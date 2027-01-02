package com.hbm.item;

import java.util.List;

import com.hbm.entity.projectile.MeteorEntity;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class MeteorRemoteItem extends Item {
    public MeteorRemoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            MeteorEntity.spawnNear(serverLevel, player.position(), false);
            player.displayClientMessage(Component.translatable("chat.meteorremote.watchhead"), false);
            level.playSound(null, player.blockPosition(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.meteor_remote.desc").withStyle(ChatFormatting.GRAY));
    }
}
