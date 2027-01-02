package com.hbm.block;

import com.hbm.blockentity.SatelliteLinkerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SatelliteLinkerBlock extends AbstractMachineBlock {
    public static final MapCodec<SatelliteLinkerBlock> CODEC = simpleCodec(SatelliteLinkerBlock::new);

    public SatelliteLinkerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SatelliteLinkerBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SatelliteLinkerBlockEntity(pos, state);
    }
}
