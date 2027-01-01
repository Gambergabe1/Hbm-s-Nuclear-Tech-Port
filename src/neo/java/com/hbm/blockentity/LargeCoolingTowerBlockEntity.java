package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmParticleTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Condenses the steam of a whole power plant without power. */
public final class LargeCoolingTowerBlockEntity extends AbstractCondenserBlockEntity {
    private static final int CAPACITY = 1_000_000;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(0, 0, -5, Direction.NORTH),
        new MachinePort(3, 0, -5, Direction.NORTH),
        new MachinePort(-3, 0, -5, Direction.NORTH),
        new MachinePort(0, 0, 5, Direction.SOUTH),
        new MachinePort(3, 0, 5, Direction.SOUTH),
        new MachinePort(-3, 0, 5, Direction.SOUTH),
        new MachinePort(5, 0, 0, Direction.EAST),
        new MachinePort(5, 0, 3, Direction.EAST),
        new MachinePort(5, 0, -3, Direction.EAST),
        new MachinePort(-5, 0, 0, Direction.WEST),
        new MachinePort(-5, 0, 3, Direction.WEST),
        new MachinePort(-5, 0, -3, Direction.WEST)
    );

    public LargeCoolingTowerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TOWER_LARGE.get(), pos, blockState, CAPACITY);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    public void clientTick() {
        if (isActive() && level.getGameTime() % 4 == 0) {
            level.addAlwaysVisibleParticle(
                HbmParticleTypes.COOLING_TOWER_LARGE.get(), true,
                worldPosition.getX() - 0.5D + level.random.nextDouble() * 2.0D, worldPosition.getY() + 1.0D,
                worldPosition.getZ() - 0.5D + level.random.nextDouble() * 2.0D,
                0.0D, 0.0D, 0.0D
            );
        }
    }
}
