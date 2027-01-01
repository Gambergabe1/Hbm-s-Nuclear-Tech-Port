package com.hbm.api.fluid;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** A machine's tanks seen from outside: pipes fill the inputs and drain the outputs. */
public final class MachineFluidHandler implements IFluidHandler {
    private final List<HbmFluidTank> inputs;
    private final List<HbmFluidTank> outputs;

    public MachineFluidHandler(List<HbmFluidTank> inputs, List<HbmFluidTank> outputs) {
        this.inputs = inputs;
        this.outputs = outputs;
    }

    private HbmFluidTank tank(int index) {
        return index < inputs.size() ? inputs.get(index) : outputs.get(index - inputs.size());
    }

    @Override
    public int getTanks() {
        return inputs.size() + outputs.size();
    }

    @Override
    public FluidStack getFluidInTank(int index) {
        return tank(index).getFluid();
    }

    @Override
    public int getTankCapacity(int index) {
        return tank(index).getCapacity();
    }

    @Override
    public boolean isFluidValid(int index, FluidStack stack) {
        return index < inputs.size() && inputs.get(index).isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        for (HbmFluidTank tank : inputs) {
            if (tank.isFluidValid(resource)) {
                return tank.fill(resource, action);
            }
        }
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        for (HbmFluidTank tank : outputs) {
            FluidStack drained = tank.drain(resource, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (HbmFluidTank tank : outputs) {
            FluidStack drained = tank.drain(maxDrain, action);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }
}
