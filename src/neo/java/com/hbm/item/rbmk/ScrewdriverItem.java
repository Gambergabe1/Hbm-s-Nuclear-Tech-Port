package com.hbm.item.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.block.rbmk.RBMKLid;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Takes the lid off reactor columns. */
public class ScrewdriverItem extends Item {
    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof RBMKColumnBlock) || state.getValue(RBMKColumnBlock.LID) == RBMKLid.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            BlockPos top = RBMKColumnBlock.basePos(state, pos).above(RBMKColumnBlock.HEIGHT);
            Block.popResource(level, top, RBMKColumnBlock.lidItem(state.getValue(RBMKColumnBlock.LID)));
            RBMKColumnBlock.setLid(level, state, pos, RBMKLid.NONE);
            if (context.getPlayer() != null) {
                stack.hurtAndBreak(1, context.getPlayer(), LivingEntity.getSlotForHand(context.getHand()));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.screwdriver1"));
        tooltip.add(Component.translatable("desc.screwdriver2"));
    }
}
