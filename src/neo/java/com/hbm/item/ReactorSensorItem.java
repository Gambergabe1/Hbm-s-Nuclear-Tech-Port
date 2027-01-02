package com.hbm.item;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Remembers a nuclear reactor for a remote control. */
public final class ReactorSensorItem extends Item {
    public ReactorSensorItem(Properties properties) {
        super(properties);
    }

    /** Before the block gets to open its window. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        AbstractReactorBlockEntity reactor = AbstractReactorBlockEntity.at(level, context.getClickedPos());
        if (reactor == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            stack.set(HbmDataComponents.LINKED_POS, reactor.getBlockPos());
            level.playSound(null, context.getClickedPos(), HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos target = stack.get(HbmDataComponents.LINKED_POS);
        if (target == null) {
            tooltip.add(Component.translatable("gui.hbm.reactor.sensor.unset"));
        } else {
            tooltip.add(Component.translatable("gui.hbm.reactor.sensor.set", target.getX(), target.getY(), target.getZ()));
        }
    }
}
