package com.hbm.item;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Sets off its bomb as soon as it is let go of. */
public class DeadmanDetonatorItem extends DetonatorItem {
    public DeadmanDetonatorItem(Properties properties) {
        super(properties, false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && stack.has(HbmDataComponents.DETONATOR_TARGETS)) {
            stack.get(HbmDataComponents.DETONATOR_TARGETS).forEach(pos -> detonate(level, pos));
            entity.discard();
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.set(1, Component.translatable("item.hbm.detonator_deadman.desc").withStyle(ChatFormatting.GRAY));
    }
}
