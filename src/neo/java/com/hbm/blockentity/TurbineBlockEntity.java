package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.menu.TurbineMenu;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** One block that connects to cables and pipes on all sides. */
public final class TurbineBlockEntity extends AbstractTurbineBlockEntity {
    private static final int MAX_POWER = 1_000_000;
    private static final int MAX_RUNS = 1_200;

    public TurbineBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TURBINE.get(), pos, blockState, TurbineMenu.Kind.SMALL, MAX_POWER);
    }

    @Override
    protected int maxRuns(FluidEnergyRecipe recipe, int steam) {
        return MAX_RUNS;
    }

    @Override
    protected List<MachinePort> powerPorts() {
        return MachinePort.ALL_SIDES;
    }

    @Override
    protected List<MachinePort> fluidPorts() {
        return MachinePort.ALL_SIDES;
    }

    @Override
    protected Direction portFacing() {
        return Direction.NORTH;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineTurbine");
    }
}
