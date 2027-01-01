package com.hbm.machine;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.FluidStack;

/** What the renderer of a machine shows of a tank. It changes in steps, so that clients need few updates. */
public final class ShownFluid {
    private static final int STEPS = 32;

    /** A block entity that shows one of its tanks. */
    public interface Holder {
        ShownFluid getShownFluid();
    }

    private FluidStack fluid = FluidStack.EMPTY;
    private int step;

    /** Returns whether clients need to know. */
    public boolean update(FluidStack contents, int capacity) {
        int newStep = (int) Math.ceilDiv((long) contents.getAmount() * STEPS, capacity);
        if (newStep == step && FluidStack.isSameFluidSameComponents(fluid, contents)) {
            return false;
        }
        fluid = contents.copy();
        step = newStep;
        return true;
    }

    public FluidStack fluid() {
        return fluid;
    }

    /** From 0 to 1. */
    public float level() {
        return (float) step / STEPS;
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown_fluid", fluid.saveOptional(registries));
        tag.putInt("shown_level", step);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        fluid = FluidStack.parseOptional(registries, tag.getCompound("shown_fluid"));
        step = tag.getInt("shown_level");
    }
}
