package com.hbm.blockentity.collider;

import com.hbm.api.block.LookInfo;
import com.hbm.api.energy.HbmEnergyStorage;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.util.ShortNumber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Locale;

/** A large buffer that a particle accelerator takes power from. */
public final class ColliderPlugBlockEntity extends BlockEntity implements LookInfo {
    public static final int CAPACITY = 1_000_000_000;
    private static final int SYNC_INTERVAL = 10;

    private boolean changedSinceSync;
    private final HbmEnergyStorage energy = new HbmEnergyStorage(CAPACITY, CAPACITY, 0) {
        @Override
        protected void onEnergyChanged() {
            changedSinceSync = true;
            setChanged();
        }
    };

    public ColliderPlugBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HADRON_POWER.get(), pos, blockState);
    }

    public HbmEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Empties it as far as there is enough for whole charges. */
    public int takeCharges(int energyPerCharge) {
        int charges = energy.getEnergyStored() / energyPerCharge;
        take(charges * energyPerCharge);
        return charges;
    }

    /** Returns how much there was, up to the given amount. */
    public int take(int amount) {
        int taken = Math.min(amount, energy.getEnergyStored());
        energy.setEnergyStored(energy.getEnergyStored() - taken);
        return taken;
    }

    public void serverTick() {
        if (changedSinceSync && level.getGameTime() % SYNC_INTERVAL == 0) {
            changedSinceSync = false;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public List<Component> getLookInfo() {
        int stored = energy.getEnergyStored();
        return List.of(
            Component.literal(ShortNumber.format(stored) + "HE / " + ShortNumber.format(CAPACITY) + "HE"),
            Component.literal(String.format(Locale.ROOT, "%.1f%%", 100.0D * stored / CAPACITY))
        );
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergyStored(tag.getInt("power"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
