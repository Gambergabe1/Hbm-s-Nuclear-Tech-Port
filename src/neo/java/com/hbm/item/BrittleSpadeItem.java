package com.hbm.item;

import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Digs up what is hidden in a certain kind of dirt. */
public final class BrittleSpadeItem extends LoreItem {
    public BrittleSpadeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(HbmBlocks.NTM_DIRT)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.destroyBlock(pos, false);
            List.of(HbmItems.HS_ELEMENTS, HbmItems.HS_ARSENIC, HbmItems.HS_VAULT).forEach(item -> Block.popResource(level, pos, new ItemStack(item.get())));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
