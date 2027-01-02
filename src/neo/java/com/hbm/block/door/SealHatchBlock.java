package com.hbm.block.door;

import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Fills a frame for as long as the frame and the other hatches around it are there. Nothing else breaks it. */
public final class SealHatchBlock extends Block {
    public static final MapCodec<SealHatchBlock> CODEC = simpleCodec(SealHatchBlock::new);

    public SealHatchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SealHatchBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean holds = direction.getAxis().isVertical()
            || neighbor.is(this) || neighbor.is(HbmBlocks.SEAL_FRAME) || neighbor.is(HbmBlocks.SEAL_CONTROLLER);
        return holds ? state : Blocks.AIR.defaultBlockState();
    }
}
