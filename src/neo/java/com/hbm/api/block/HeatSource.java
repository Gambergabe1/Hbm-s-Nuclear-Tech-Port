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
