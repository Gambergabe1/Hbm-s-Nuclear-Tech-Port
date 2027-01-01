package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyStorage;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayList;
import java.util.List;

/** Condenses a lot of steam in little space, but its fans need power. */
public final class PoweredCondenserBlockEntity extends AbstractCondenserBlockEntity {
    private static final int CAPACITY = 1_000_000;
    private static final int MAX_POWER = 10_000_000;
    private static final int POWER_PER_MB = 10;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(4, 1, 0, Direction.EAST),
        new MachinePort(-4, 1, 0, Direction.WEST),
        new MachinePort(1, 1, -2, Direction.NORTH),
        new MachinePort(-1, 1, -2, Direction.NORTH),
        new MachinePort(1, 1, 2, Direction.SOUTH),
        new MachinePort(-1, 1, 2, Direction.SOUTH)
    );

    private final HbmEnergyStorage energyStorage = new HbmEnergyStorage(MAX_POWER, MAX_POWER, 0) {
        @Override
        protected void onEnergyChanged() {
            onTankChanged();
        }
    };

    public PoweredCondenserBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CONDENSER_POWERED.get(), pos, blockState, CAPACITY);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    @Override
    protected int limit() {
        return energyStorage.getEnergyStored() / POWER_PER_MB;
    }

    @Override
    protected void onCondensed(int amount) {
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() - amount * POWER_PER_MB);
    }

    /** The fans blow air out at the front and at the back. */
    @Override
    public void clientTick() {
        if (!isActive() || level.getGameTime() % 4 != 0) {
            return;
        }
        for (int side = -1; side <= 1; side += 2) {
            Vec3i out = AbstractMultiblockMachineBlock.rotate(new Vec3i(0, 0, side), facing());
            level.addParticle(
                ParticleTypes.CLOUD,
                worldPosition.getX() + 0.5D + out.getX() * 1.5D, worldPosition.getY() + 1.5D, worldPosition.getZ() + 0.5D + out.getZ() * 1.5D,
                out.getX() * 0.1D, 0.0D, out.getZ() * 0.1D
            );
        }
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(String.format("%,d / %,d HE", energyStorage.getEnergyStored(), MAX_POWER)));
        lines.addAll(super.getLookInfo());
        return lines;
    }

    @Override
    protected void saveMachineData(CompoundTag tag) {
        tag.putInt("power", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadMachineData(CompoundTag tag) {
        energyStorage.setEnergyStored(tag.getInt("power"));
    }
}
