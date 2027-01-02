package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there so that the model is drawn. */
public final class WatzPumpBlockEntity extends BlockEntity {
    public WatzPumpBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.WATZ_PUMP.get(), pos, blockState);
    }
}
