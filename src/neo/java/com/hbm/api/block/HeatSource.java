package com.hbm.api.block;

import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** A block entity that stores heat, in TU, for the machine that stands on it. */
public interface HeatSource {
    int getHeatStored();

    void useUpHeat(int heat);

    /**
     * Lets heat flow up from the heat source below into a machine, or cools the machine down if there is no hotter one.
     *
     * @param stored    what the machine has
     * @param diffusion the part of the difference that flows each tick
     * @return what the machine has afterwards
     */
    static int pull(Level level, BlockPos pos, int stored, int max, double diffusion) {
        HeatSource source = below(level, pos);
        int difference = source == null ? 0 : source.getHeatStored() - stored;
        if (difference > 0) {
            int pulled = Math.clamp((long) Math.ceil(difference * diffusion), 0, max - stored);
            source.useUpHeat(pulled);
            return stored + pulled;
        }
        return source == null || difference < 0 ? Math.max(stored - Math.max(stored / 1_000, 1), 0) : stored;
    }

    /** The heat source right below a block, or null. Large ones only give off heat in the middle of their top. */
    @Nullable
    static HeatSource below(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState state = level.getBlockState(below);
        if (state.getBlock() instanceof AbstractMultiblockMachineBlock machine) {
            BlockPos origin = machine.originOf(state, below);
            return origin.getX() == below.getX() && origin.getZ() == below.getZ()
                && level.getBlockEntity(origin) instanceof HeatSource source ? source : null;
        }
        return level.getBlockEntity(below) instanceof HeatSource source ? source : null;
    }
}
