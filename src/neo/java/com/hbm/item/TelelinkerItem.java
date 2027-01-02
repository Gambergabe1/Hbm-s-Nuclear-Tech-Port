package com.hbm.item;

import java.util.List;

import com.hbm.blockentity.TeleporterBlockEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.LegacyTooltipUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Remembers a block and makes a teleporter send everything there. */
public final class TelelinkerItem extends Item {
    public TelelinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(HbmDataComponents.LINKED_POS) || super.isFoil(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos target = stack.get(HbmDataComponents.LINKED_POS);
        if (!player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                stack.set(HbmDataComponents.LINKED_POS, clicked.immutable());
                report(level, player, "chat.telelink.set", clicked);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (target == null || !(level.getBlockEntity(clicked) instanceof TeleporterBlockEntity teleporter)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            teleporter.setTarget(target);
            stack.remove(HbmDataComponents.LINKED_POS);
            report(level, player, "chat.telelink.linked", target);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void report(Level level, Player player, String message, BlockPos pos) {
        player.sendSystemMessage(Component.translatable(message, pos.getX(), pos.getY(), pos.getZ()));
        level.playSound(null, player.blockPosition(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LegacyTooltipUtil.appendLegacyDescription(this, stack, tooltip);
        BlockPos target = stack.get(HbmDataComponents.LINKED_POS);
        tooltip.add(target == null ? Component.translatable("chat.posnoset") : Component.translatable("chat.possetxyz", target.getX(), target.getY(), target.getZ()));
    }
}
