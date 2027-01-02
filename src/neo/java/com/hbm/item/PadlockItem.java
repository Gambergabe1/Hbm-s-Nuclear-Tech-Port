package com.hbm.item;

import java.util.List;

import com.hbm.lock.BlockLock;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Hangs on containers; how well it resists bobby pins is a data component. */
public final class PadlockItem extends KeyItem {
    public PadlockItem(Properties properties) {
        super(properties, false);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockLock lock = new BlockLock(getPins(stack), stack.getOrDefault(HbmDataComponents.PICK_CHANCE, 0.0F));
        if (lock.pins() == 0 || level.isClientSide || !BlockLock.attach(level, context.getClickedPos(), lock)) {
            return InteractionResult.PASS;
        }
        level.playSound(null, context.getClickedPos(), HbmSoundEvents.BLOCK_LOCK_HANG, SoundSource.PLAYERS, 1.0F, 1.0F);
        stack.consume(1, context.getPlayer());
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int percent = Math.round(stack.getOrDefault(HbmDataComponents.PICK_CHANCE, 0.0F) * 100.0F);
        tooltip.add(Component.translatable("desc.padlock.pick_chance", percent).withStyle(ChatFormatting.GRAY));
    }
}
