package com.hbm.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.TurbineMenu;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class LargeTurbineBlockEntity extends AbstractTurbineBlockEntity {
    private static final int MAX_POWER = 100_000_000;
    private static final List<MachinePort> POWER_PORTS = List.of(new MachinePort(0, 0, 4, Direction.SOUTH));
    private static final List<MachinePort> FLUID_PORTS = List.of(
        new MachinePort(2, 0, 0, Direction.EAST),
        new MachinePort(-2, 0, 0, Direction.WEST)
    );

    public LargeTurbineBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_LARGE_TURBINE.get(), pos, blockState, TurbineMenu.Kind.LARGE, MAX_POWER);
    }

    /** A tenth of the steam in the tank every tick. */
    @Override
    protected int maxRuns(FluidEnergyRecipe recipe, int steam) {
        return Mth.positiveCeilDiv(Mth.positiveCeilDiv(steam, 10), recipe.fluid().amount());
    }

    @Override
    protected List<MachinePort> powerPorts() {
        return POWER_PORTS;
    }

    @Override
    protected List<MachinePort> fluidPorts() {
        return FLUID_PORTS;
    }

    @Override
    protected Direction portFacing() {
        return getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineLargeTurbine");
    }
}
