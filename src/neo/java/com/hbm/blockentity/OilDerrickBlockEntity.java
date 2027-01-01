package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class OilDerrickBlockEntity extends AbstractOilDrillBlockEntity {
    /** The middle of each side, for machines that are three blocks wide. */
    static final List<MachinePort> SIDE_PORTS = Direction.Plane.HORIZONTAL.stream()
        .map(side -> new MachinePort(side.getNormal().multiply(2), side))
        .toList();

    public OilDerrickBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_WELL.get(), pos, blockState, 100_000, 100, 50, 500, 100);
    }

    @Override
    protected List<MachinePort> ports() {
        return SIDE_PORTS;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.oilWell");
    }
}
