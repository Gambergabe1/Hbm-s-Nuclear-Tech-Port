package com.hbm.block;

import com.hbm.radiation.ChunkRadiation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Soaks up some radiation once, a few seconds after it is placed. */
public final class PorousStoneBlock extends Block {
    private static final float ABSORBED = 10.0F;

    public PorousStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, 90 + level.random.nextInt(20));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiation.decrease(level, pos, ABSORBED);
    }
}
