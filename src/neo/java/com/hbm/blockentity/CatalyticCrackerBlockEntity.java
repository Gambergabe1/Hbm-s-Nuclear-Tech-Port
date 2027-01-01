package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Breaks heavy fluids down with steam. */
public final class CatalyticCrackerBlockEntity extends AbstractFluidTowerBlockEntity {
    private static final int STEAM_CAPACITY = 8_000;
    private static final int STEAM_PER_RUN = 200;
    /** Spent steam is as dense as water, so there is a hundredth of it. */
    private static final int SPENT_STEAM_PER_RUN = 2;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(1, 0, -4, Direction.NORTH),
        new MachinePort(-2, 0, -4, Direction.NORTH),
        new MachinePort(1, 0, 4, Direction.SOUTH),
        new MachinePort(-2, 0, 4, Direction.SOUTH),
        new MachinePort(3, 0, -2, Direction.EAST),
        new MachinePort(3, 0, 2, Direction.EAST),
        new MachinePort(-4, 0, -2, Direction.WEST),
        new MachinePort(-4, 0, 2, Direction.WEST)
    );

    private final HbmFluidTank steam = new HbmFluidTank(STEAM_CAPACITY, fluid -> fluid.is(HbmFluids.STEAM.source().get())).setChangeListener(this::onTankChanged);
    private final HbmFluidTank spentSteam = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::onTankChanged);

    public CatalyticCrackerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CATALYTIC_CRACKER.get(), pos, blockState, FluidProcessRecipe.Kind.CRACKING);
        inputs.add(steam);
        outputs.add(spentSteam);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    protected boolean canRun(FluidProcessRecipe recipe) {
        return super.canRun(recipe) && steam.getFluidAmount() >= STEAM_PER_RUN && spentSteam.getSpace() >= SPENT_STEAM_PER_RUN;
    }

    @Override
    protected void process(FluidProcessRecipe recipe) {
        do {
            recipe.run(input, outputs);
            steam.drain(STEAM_PER_RUN, IFluidHandler.FluidAction.EXECUTE);
            spentSteam.fill(new FluidStack(HbmFluids.SPENTSTEAM.source().get(), SPENT_STEAM_PER_RUN), IFluidHandler.FluidAction.EXECUTE);
        } while (canRun(recipe));
    }
}
