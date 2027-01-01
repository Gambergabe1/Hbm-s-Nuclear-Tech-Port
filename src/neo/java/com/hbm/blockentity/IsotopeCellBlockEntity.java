package com.hbm.blockentity;

import com.hbm.block.IsotopeCellBlock;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class IsotopeCellBlockEntity extends AbstractPassiveGeneratorBlockEntity {
    private final int production;

    public IsotopeCellBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.ISOTOPE_CELL.get(), pos, blockState, ((IsotopeCellBlock) blockState.getBlock()).getMaxPower());
        production = ((IsotopeCellBlock) blockState.getBlock()).getProduction();
    }

    @Override
    protected int production() {
        return production;
    }
}
