package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyStorage;
import com.hbm.machine.MachinePort;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** A block that makes power on its own and hands it to its neighbours. */
public abstract class AbstractPassiveGeneratorBlockEntity extends BlockEntity {
    private final HbmEnergyStorage energyStorage;

    protected AbstractPassiveGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int maxPower) {
        super(type, pos, blockState);
        energyStorage = new HbmEnergyStorage(maxPower, 0, maxPower).setChangeListener(this::setChanged);
    }

    /** In HE per tick. */
    protected abstract int production();

    public final IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public final void serverTick() {
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() + production());
        MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, energyStorage);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergyStored(tag.getInt("power"));
    }
}
