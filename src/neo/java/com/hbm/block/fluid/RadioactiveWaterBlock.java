package com.hbm.block.fluid;

import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Cools molten things down. One can swim in it, for a while. */
public final class RadioactiveWaterBlock extends ReactiveLiquidBlock {
    public RadioactiveWaterBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, false, 1.0F, 1);
    }

    @Override
    protected boolean isThick() {
        return false;
    }

    @Override
    protected void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (level.isLoaded(neighbour) && isMolten(level.getBlockState(neighbour))) {
                level.setBlockAndUpdate(neighbour, switch (direction) {
                    case UP -> Contamination.sellafite(0, random);
                    case DOWN -> HbmBlocks.GRAVEL_OBSIDIAN.get().defaultBlockState();
                    default -> Blocks.COBBLESTONE.defaultBlockState();
                });
            }
        }
    }
}
