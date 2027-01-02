package com.hbm.machine;

import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * A machine that is built out of single blocks around a core.
 *
 * @param blocks  what has to stand where, relative to the core while it faces north
 * @param machine what the blocks turn into
 * @param origin  where the origin of the machine is, relative to the core
 */
public record StructureBlueprint(Map<Vec3i, ? extends Supplier<? extends Block>> blocks, Supplier<? extends AbstractMultiblockMachineBlock> machine, Vec3i origin) {
    private static BlockPos at(BlockPos core, Direction facing, Vec3i offset) {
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

    /** Turns the blocks and the core into the machine. */
    public void assemble(Level level, BlockPos core, Direction facing) {
        blocks.keySet().forEach(offset -> level.setBlock(at(core, facing, offset), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        level.setBlock(core, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        machine.get().build(level, at(core, facing, origin), facing);
    }

    /** Turns the machine back into the blocks it was made of, without the core. */
    public void takeApart(Level level, BlockPos machineOrigin, Direction facing) {
        level.removeBlock(machineOrigin, false);
        BlockPos core = machineOrigin.subtract(AbstractMultiblockMachineBlock.rotate(origin, facing));
        blocks.forEach((offset, block) -> level.setBlock(at(core, facing, offset), block.get().defaultBlockState(), Block.UPDATE_ALL));
    }
}
