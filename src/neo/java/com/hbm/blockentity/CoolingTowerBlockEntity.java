package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmParticleTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Condenses steam without power. */
public final class CoolingTowerBlockEntity extends AbstractCondenserBlockEntity {
    private static final int CAPACITY = 100_000;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(0, 0, -3, Direction.NORTH),
        new MachinePort(0, 0, 3, Direction.SOUTH),
        new MachinePort(3, 0, 0, Direction.EAST),
        new MachinePort(-3, 0, 0, Direction.WEST)
    );

    public CoolingTowerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TOWER_SMALL.get(), pos, blockState, CAPACITY);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    public void clientTick() {
        if (isActive() && level.getGameTime() % 4 == 0) {
            level.addAlwaysVisibleParticle(
                HbmParticleTypes.COOLING_TOWER_SMALL.get(), true,
                worldPosition.getX() + 0.5D, worldPosition.getY() + 18.0D, worldPosition.getZ() + 0.5D,
                0.0D, 0.0D, 0.0D
            );
        }
    }
}
