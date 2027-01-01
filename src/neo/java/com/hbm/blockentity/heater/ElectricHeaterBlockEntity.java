package com.hbm.blockentity.heater;

import java.util.List;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/** Has no menu: hand tools set how much power it uses. */
public final class ElectricHeaterBlockEntity extends AbstractHeaterBlockEntity {
    public static final int MAX_SETTING = 10;
    private static final int OUTPUT_PER_SETTING = 100;
    private static final double PULL_EFFICIENCY = 0.85D;
    private static final int BUFFERED_TICKS = 20;

    private int setting = 1;
    private int power;

    private final IEnergyStorage energyStorage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            int accepted = Math.max(0, Math.min(amount, getMaxEnergyStored() - power));
            if (!simulate) {
                power += accepted;
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return power;
        }

        @Override
        public int getMaxEnergyStored() {
            return consumption() * BUFFERED_TICKS;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    };

    public ElectricHeaterBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEATER_ELECTRIC.get(), pos, blockState, 0);
    }

    /** Power per tick. */
    public int consumption() {
        return (int) (Math.pow(setting, 1.4D) * 200.0D);
    }

    public int getSetting() {
        return setting;
    }

    public void turn(int change) {
        setting = Math.floorMod(setting + change, MAX_SETTING + 1);
        setChanged();
        syncToClients();
    }

    @Override
    protected void serverTick() {
        heat = (int) (heat * 0.999D);
        pullHeat(PULL_EFFICIENCY, Integer.MAX_VALUE);
        boolean working = setting > 0 && power >= consumption();
        output = working ? setting * OUTPUT_PER_SETTING : 0;
        if (working) {
            power -= consumption();
            heat += output;
        }
        setActive(working);
    }

    @Nullable
    @Override
    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    @Override
    protected void addLookInfo(List<Component> lines) {
        lines.add(incoming(String.format("%,d HE/t", consumption())));
        lines.add(outgoing(String.format("%,d TU/t", setting * OUTPUT_PER_SETTING)));
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, net.minecraft.world.entity.player.Player player) {
        return null;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void saveClientData(CompoundTag tag) {
        tag.putInt("setting", setting);
    }

    @Override
    protected void saveHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("setting", setting);
        tag.putInt("power", power);
    }

    @Override
    protected void loadHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        setting = Math.clamp(tag.getInt("setting"), 0, MAX_SETTING);
        power = tag.getInt("power");
    }
}
