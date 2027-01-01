package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** One block that condenses 100 mB per tick. */
public final class CondenserBlockEntity extends AbstractCondenserBlockEntity {
    private static final int CAPACITY = 100;

    public CondenserBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CONDENSER.get(), pos, blockState, CAPACITY);
    }

    @Override
    protected List<MachinePort> ports() {
        return MachinePort.ALL_SIDES;
    }

    @Override
    protected Direction portFacing() {
        return Direction.NORTH;
    }
}
