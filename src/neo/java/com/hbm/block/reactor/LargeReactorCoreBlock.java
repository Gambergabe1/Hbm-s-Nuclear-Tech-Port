package com.hbm.block.reactor;

import com.hbm.block.AbstractHatchedCoreBlock;
import com.hbm.blockentity.reactor.LargeReactorBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LargeReactorCoreBlock extends AbstractHatchedCoreBlock {
    public static final MapCodec<LargeReactorCoreBlock> CODEC = simpleCodec(LargeReactorCoreBlock::new);

    public LargeReactorCoreBlock(Properties properties) {
        super(properties, LargeReactorBlockEntity.HATCH_DISTANCE);
    }

    @Override
    protected MapCodec<LargeReactorCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeReactorBlockEntity(pos, state);
    }
}
