package com.hbm.machine;

import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.function.Supplier;

/**
 * A machine that is built out of single blocks around a core.
 *
 * @param pattern the blocks
 * @param machine what they turn into
 * @param origin  where the origin of the machine is, relative to the core
 */
public record StructureBlueprint(BlockPattern pattern, Supplier<? extends AbstractMultiblockMachineBlock> machine, Vec3i origin) {
    public StructureBlueprint(Map<Vec3i, ? extends Supplier<? extends Block>> blocks, Supplier<? extends AbstractMultiblockMachineBlock> machine, Vec3i origin) {
        this(new BlockPattern(blocks), machine, origin);
    }

    /** Turns the blocks and the core into the machine. */
    public void assemble(Level level, BlockPos core, Direction facing) {
        pattern.blocks().keySet().forEach(offset -> level.setBlock(BlockPattern.at(core, facing, offset), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        level.setBlock(core, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        machine.get().build(level, BlockPattern.at(core, facing, origin), facing);
    }

    /** Turns the machine back into the blocks it was made of, without the core. */
    public void takeApart(Level level, BlockPos machineOrigin, Direction facing) {
        level.removeBlock(machineOrigin, false);
        BlockPos core = machineOrigin.subtract(AbstractMultiblockMachineBlock.rotate(origin, facing));
        pattern.blocks().forEach((offset, block) -> level.setBlock(BlockPattern.at(core, facing, offset), block.get().defaultBlockState(), Block.UPDATE_ALL));
    }
}
