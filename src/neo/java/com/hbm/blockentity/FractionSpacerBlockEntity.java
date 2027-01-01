package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there so that the model is drawn. */
public final class FractionSpacerBlockEntity extends BlockEntity {
    public FractionSpacerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.FRACTION_SPACER.get(), pos, blockState);
    }
}
