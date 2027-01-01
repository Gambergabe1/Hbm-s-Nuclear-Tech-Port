package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Turns spent steam back into water. */
public abstract class AbstractCondenserBlockEntity extends AbstractTankMachineBlockEntity {
    /** How long it still counts as working after the last steam, in ticks. */
    private static final int RUN_OUT = 20;

    private final HbmFluidTank steam;
    private final HbmFluidTank water;
    private int workTime;

    protected AbstractCondenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int capacity) {
        super(type, pos, blockState);
        steam = new HbmFluidTank(capacity, fluid -> fluid.is(HbmFluids.SPENTSTEAM.source().get())).setChangeListener(this::onTankChanged);
        water = new HbmFluidTank(capacity).setChangeListener(this::onTankChanged);
        inputs.add(steam);
        outputs.add(water);
    }

    protected abstract List<MachinePort> ports();

    /** How much it can condense right now. */
    protected int limit() {
        return Integer.MAX_VALUE;
    }

    protected void onCondensed(int amount) {
    }

    @Override
    protected void serverTick() {
        int amount = Math.min(limit(), Math.min(steam.getFluidAmount(), water.getSpace()));
        if (amount > 0) {
            steam.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            water.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
            onCondensed(amount);
            workTime = RUN_OUT;
        } else if (workTime > 0) {
            workTime--;
        }
        setActive(workTime > 0);
        MachinePort.pushFluid(level, worldPosition, portFacing(), ports(), water);
    }

    /** Which way the ports are turned. */
    protected Direction portFacing() {
        return facing();
    }
}
