package com.hbm.explosion;

import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** What extreme heat does to the world. */
public final class Scorching {
    private Scorching() {
    }

    /** @param x how far the column is from the middle */
    public static void scorchColumn(ServerLevel level, BlockPos center, int x, int z, int radius) {
        int left = radius * radius - x * x - z * z;
        if (left < 0) {
            return;
        }
        int reach = (int) Math.sqrt(left);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = reach; y >= -reach; y--) {
            pos.setWithOffset(center, x, y, z);
            BlockState scorched = scorched(level.getBlockState(pos));
            if (scorched != null) {
                level.setBlock(pos, scorched, Block.UPDATE_ALL);
            }
        }
    }

    /** Null if it stays what it is. */
    @Nullable
    private static BlockState scorched(BlockState state) {
        if (state.isAir()) {
            return null;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(HbmBlocks.FROZEN_GRASS.get()) || state.is(HbmBlocks.FROZEN_DIRT.get())) {
            return Blocks.DIRT.defaultBlockState();
        }
        if (state.is(BlockTags.DIRT)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Blocks.NETHERRACK) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.COBBLED_DEEPSLATE)
            || state.is(BlockTags.STONE_BRICKS) || state.is(Blocks.OBSIDIAN)) {
            return Blocks.LAVA.defaultBlockState();
        }
        if (state.is(BlockTags.LOGS) || state.is(HbmBlocks.FROZEN_LOG.get())) {
            BlockState log = HbmBlocks.WASTE_LOG.get().defaultBlockState();
            return state.hasProperty(RotatedPillarBlock.AXIS) ? log.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)) : log;
        }
        if (state.is(BlockTags.PLANKS) || state.is(HbmBlocks.FROZEN_PLANKS.get())) {
            return HbmBlocks.WASTE_PLANKS.get().defaultBlockState();
        }
        if (state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) {
            return Blocks.WATER.defaultBlockState();
        }
        if (state.is(BlockTags.LEAVES) || state.is(Blocks.WATER) || state.is(Blocks.ICE) || state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) {
            return Blocks.AIR.defaultBlockState();
        }
        return null;
    }
}
