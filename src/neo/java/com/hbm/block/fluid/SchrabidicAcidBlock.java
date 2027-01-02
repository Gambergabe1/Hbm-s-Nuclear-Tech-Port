package com.hbm.block.fluid;

import com.hbm.radiation.Contamination;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Petrifies when it touches water. */
public final class SchrabidicAcidBlock extends ReactiveLiquidBlock {
    public SchrabidicAcidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, true, 10.0F, 1);
    }

    @Override
    protected void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (level.isLoaded(neighbour)) {
                BlockState other = level.getBlockState(neighbour);
                if (isLiquid(other) && !isMolten(other)) {
                    level.setBlockAndUpdate(pos, Contamination.sellafite(0, random));
                    return;
                }
            }
        }
    }
}
