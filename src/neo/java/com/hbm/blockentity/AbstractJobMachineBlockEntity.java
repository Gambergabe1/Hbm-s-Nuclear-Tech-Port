package com.hbm.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An electric machine that works on one job at a time, whatever goes in or comes out.
 * Running out of power or of output space pauses the job; taking its ingredients away cancels it.
 */
public abstract class AbstractJobMachineBlockEntity extends AbstractPoweredMachineBlockEntity {
    protected int progressPerTick = 1;
    protected int consumption = 100;

    protected AbstractJobMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int maxPower) {
        super(type, pos, blockState, slotCount, maxPower);
    }

    /** Whether everything the next job takes in is there. */
    protected abstract boolean hasInputs();

    /** Whether everything the next job may make has a place to go. */
    protected abstract boolean hasOutputSpace();

    /** Takes the ingredients and stores the products. */
    protected abstract void finishJob();

    protected final void tickJob() {
        boolean changed = chargeFromBatterySlot(SLOT_BATTERY) > 0;
        boolean ready = hasInputs();
        boolean running = ready && energyStorage.getEnergyStored() >= consumption && hasOutputSpace();
        if (running) {
            energyStorage.consumeEnergy(consumption);
            progress += progressPerTick;
            if (progress >= maxProgress) {
                finishJob();
                progress = 0;
            }
            changed = true;
        } else if (!ready && progress > 0) {
            progress = 0;
            changed = true;
        }
        setActive(running);
        if (changed) {
            setChanged();
        }
    }
}
