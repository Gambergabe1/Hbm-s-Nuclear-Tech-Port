package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyStorage;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmTags;
import com.hbm.util.ElectricArcs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Strikes everything alive around it for as long as it has power. */
public final class TeslaCoilBlockEntity extends BlockEntity {
    public static final double RANGE = 10.0D;
    private static final int MAX_POWER = 100_000;
    private static final int POWER_PER_STRIKE = 5_000;
    private static final double COIL_HEIGHT = 1.75D;

    private final HbmEnergyStorage energyStorage = new HbmEnergyStorage(MAX_POWER, MAX_POWER, 0).setChangeListener(this::setChanged);
    private boolean striking;

    public TeslaCoilBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.TESLA.get(), pos, blockState);
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public boolean isStriking() {
        return striking;
    }

    public Vec3 coil() {
        return worldPosition.getBottomCenter().add(0.0D, COIL_HEIGHT, 0.0D);
    }

    public void serverTick(ServerLevel level) {
        if (level.getBlockState(worldPosition.below()).is(HbmTags.TESLA_POWER_SOURCES)) {
            energyStorage.setEnergyStored(MAX_POWER);
        }
        boolean powered = energyStorage.getEnergyStored() >= POWER_PER_STRIKE;
        if (powered) {
            energyStorage.setEnergyStored(energyStorage.getEnergyStored() - POWER_PER_STRIKE);
            ElectricArcs.strike(level, coil(), RANGE, null);
        }
        if (powered != striking) {
            striking = powered;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("striking", striking);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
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
        striking = tag.getBoolean("striking");
    }
}
