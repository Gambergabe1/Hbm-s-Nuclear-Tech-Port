package com.hbm.item;

import com.hbm.blockentity.rbmk.AbstractRBMKBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Blows up the RBMK that it is used on. */
public class MeltdownToolItem extends Item {
    private static final int COLUMN_HEIGHT = 16;

    public MeltdownToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(net.minecraft.world.item.ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        for (int i = 0; i < COLUMN_HEIGHT; i++) {
            BlockPos pos = context.getClickedPos().below(i);
            if (level.getBlockEntity(pos) instanceof AbstractRBMKBlockEntity column) {
                if (!level.isClientSide()) {
                    column.meltdown();
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return InteractionResult.PASS;
    }
}
