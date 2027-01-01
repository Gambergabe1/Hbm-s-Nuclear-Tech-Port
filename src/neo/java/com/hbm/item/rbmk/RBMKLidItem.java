package com.hbm.item.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.block.rbmk.RBMKLid;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RBMKLidItem extends Item {
    private final RBMKLid lid;

    public RBMKLidItem(Properties properties, RBMKLid lid) {
        super(properties);
        this.lid = lid;
    }

    /** Before the block's own use, which would open the column's menu. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof RBMKColumnBlock column) || column.hasLid(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            RBMKColumnBlock.setLid(level, state, pos, lid);
            level.playSound(
                null, pos, lid == RBMKLid.GLASS ? SoundEvents.GLASS_PLACE : SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F
            );
            stack.consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
