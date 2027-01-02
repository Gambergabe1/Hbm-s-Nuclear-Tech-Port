package com.hbm.machine;

import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Blocks that have to stand around a core.
 *
 * @param blocks what has to stand where, relative to the core while it faces north
 */
public record BlockPattern(Map<Vec3i, ? extends Supplier<? extends Block>> blocks) {
    public static BlockPos at(BlockPos core, Direction facing, Vec3i offset) {
        return core.offset(AbstractMultiblockMachineBlock.rotate(offset, facing));
    }

    public boolean isComplete(Level level, BlockPos core, Direction facing) {
        return blocks.entrySet().stream().allMatch(entry -> isInPlace(level, at(core, facing, entry.getKey()), entry.getValue().get()));
    }

    private static boolean isInPlace(Level level, BlockPos pos, Block block) {
        return level.isLoaded(pos) && level.getBlockState(pos).is(block);
    }

    /** Goes through the blocks that are still to be placed. */
    public void forEachMissing(Level level, BlockPos core, Direction facing, BiConsumer<BlockPos, BlockState> action) {
        blocks.forEach((offset, block) -> {
            BlockPos pos = at(core, facing, offset);
            if (!isInPlace(level, pos, block.get())) {
                action.accept(pos, block.get().defaultBlockState());
            }
        });
    }
}
