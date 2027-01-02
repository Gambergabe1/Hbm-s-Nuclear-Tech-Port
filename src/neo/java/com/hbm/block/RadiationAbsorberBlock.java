package com.hbm.block;

import com.hbm.radiation.ChunkRadiation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Cleans the chunk that it stands in of radiation. */
public final class RadiationAbsorberBlock extends Block {
    private static final int INTERVAL = 10;

    private final float absorbed;

    /** @param absorbed how much radiation it removes twice a second */
    public RadiationAbsorberBlock(float absorbed, Properties properties) {
        super(properties);
        this.absorbed = absorbed;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiation.decrease(level, pos, absorbed);
        level.scheduleTick(pos, this, INTERVAL);
    }
}
