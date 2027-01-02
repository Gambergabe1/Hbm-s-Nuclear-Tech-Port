package com.hbm.explosion;

import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** What extreme cold does to the world. */
public final class Freezing {
    private Freezing() {
    }

    public static void freeze(ServerLevel level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                freezeColumn(level, center, x, z, radius);
            }
        }
    }

    /** @param x how far the column is from the middle */
    public static void freezeColumn(ServerLevel level, BlockPos center, int x, int z, int radius) {
        int left = radius * radius - x * x - z * z;
        if (left < 0) {
            return;
        }
        int reach = (int) Math.sqrt(left);
        BlockState snow = Blocks.SNOW.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = -reach; y <= reach + 1; y++) {
            pos.setWithOffset(center, x, y, z);
            BlockState state = level.getBlockState(pos);
            BlockState frozen = y > reach ? null : frozen(state);
            if (frozen != null) {
                level.setBlock(pos, frozen, Block.UPDATE_ALL);
            } else if ((state.isAir() || state.is(BlockTags.FIRE)) && snow.canSurvive(level, pos)) {
                level.setBlock(pos, snow, Block.UPDATE_ALL);
            }
        }
    }

    /** Null if it stays what it is. */
    @Nullable
    private static BlockState frozen(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            return HbmBlocks.FROZEN_GRASS.get().defaultBlockState();
        }
        if (state.is(BlockTags.DIRT)) {
            return HbmBlocks.FROZEN_DIRT.get().defaultBlockState();
        }
        if (state.is(BlockTags.PLANKS)) {
            return HbmBlocks.FROZEN_PLANKS.get().defaultBlockState();
        }
        if (state.is(BlockTags.LOGS)) {
            BlockState log = HbmBlocks.FROZEN_LOG.get().defaultBlockState();
            return state.hasProperty(RotatedPillarBlock.AXIS) && log.hasProperty(RotatedPillarBlock.AXIS)
                ? log.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)) : log;
        }
        if (state.is(BlockTags.LEAVES)) {
            return Blocks.SNOW_BLOCK.defaultBlockState();
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(BlockTags.STONE_BRICKS)) {
            return Blocks.PACKED_ICE.defaultBlockState();
        }
        if (state.getBlock() instanceof LiquidBlock) {
            return state.is(Blocks.LAVA) ? Blocks.OBSIDIAN.defaultBlockState() : state.is(Blocks.WATER) ? Blocks.ICE.defaultBlockState() : null;
        }
        return null;
    }
}
