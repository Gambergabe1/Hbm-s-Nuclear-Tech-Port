package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.AbstractLitFacingMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A machine with a battery, tanks and slots, and a menu that shows them. The battery is always in slot 0. */
public abstract class AbstractPoweredMachineBlockEntity extends AbstractEnergyMachineBlockEntity {
    public static final int SLOT_BATTERY = 0;
    /** Menu values: charge (low and high half), progress, duration, running, capacity (two halves), option; then fluid and amount (two halves) of each tank. */
    public static final int DATA_COUNT = 8;

    protected int progress;
    protected int maxProgress = 100;
    private boolean active;

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return canInsert(slot) ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return canExtract(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    /** Menu values travel as shorts, so large ones are split in two. */
    protected final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> energyStorage.getEnergyStored() >>> 16;
                case 2 -> progress;
                case 3 -> maxProgress;
                case 4 -> active ? 1 : 0;
                case 5 -> energyStorage.getMaxEnergyStored() & 0xFFFF;
                case 6 -> energyStorage.getMaxEnergyStored() >>> 16;
                case 7 -> option();
                default -> {
                    HbmFluidTank tank = tanks().get((index - DATA_COUNT) / 3);
                    yield switch ((index - DATA_COUNT) % 3) {
                        case 0 -> BuiltInRegistries.FLUID.getId(tank.getFluid().getFluid());
                        case 1 -> tank.getFluidAmount() & 0xFFFF;
                        default -> tank.getFluidAmount() >>> 16;
                    };
                }
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return dataCount(tanks().size());
        }
    };

    protected AbstractPoweredMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int maxPower) {
        super(type, pos, blockState, slotCount, maxPower, maxPower, 0);
    }

    public static int dataCount(int tanks) {
        return DATA_COUNT + 3 * tanks;
    }

    /** Every tank of the machine, in the order the menu shows them. */
    protected List<HbmFluidTank> tanks() {
        return List.of();
    }

    /** A setting the menu shows. */
    protected int option() {
        return 0;
    }

    public final IItemHandler getItemHandler() {
        return itemHandler;
    }

    /** What pipes see, or null if the machine has nothing to do with fluids. */
    @Nullable
    public IFluidHandler getFluidHandler() {
        return null;
    }

    /** Whether pipes and hoppers may fill this slot. */
    protected abstract boolean canInsert(int slot);

    /** Whether pipes and hoppers may empty this slot. */
    protected abstract boolean canExtract(int slot);

    public final boolean isActive() {
        return active;
    }

    protected final void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            syncToClients();
        }
    }

    /** Switches the lights on the block on or off; for blocks that are an {@link AbstractLitFacingMachineBlock}. */
    protected final void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (level != null && state.getValue(AbstractLitFacingMachineBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(AbstractLitFacingMachineBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    public abstract void serverTick();

    /** Effects around the machine. */
    public void clientTick() {
    }

    protected final void syncToClients() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("active", active);
        saveClientData(tag, registries);
        return tag;
    }

    /** What the renderer needs; {@link #loadTankData} reads it back. */
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected final void loadMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        active = tag.getBoolean("active");
        progress = tag.getInt("progress");
        loadTankData(tag, registries);
    }

    @Override
    protected final void saveMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("progress", progress);
        saveTankData(tag, registries);
    }

    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
    }
}
