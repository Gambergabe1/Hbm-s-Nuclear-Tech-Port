package com.hbm.blockentity.heater;

import java.util.ArrayList;
import java.util.List;

import com.hbm.api.block.HeatSource;
import com.hbm.api.block.LookInfo;
import com.hbm.blockentity.AbstractMachineBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

/** Makes heat and keeps it until the machine on top takes it. */
public abstract class AbstractHeaterBlockEntity extends AbstractMachineBlockEntity implements HeatSource, LookInfo {
    /** The menu values all heaters have. */
    public static final int VALUE_HEAT = 0;
    public static final int VALUE_OUTPUT = 1;
    public static final int VALUE_ACTIVE = 2;
    public static final int FIRST_OWN_VALUE = 3;
    private static final int SYNC_INTERVAL = 10;

    protected int heat;
    /** How much heat it makes at the moment, in TU per tick. */
    protected int output;
    private boolean active;
    private int syncedHeat;
    private int syncedOutput;

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return canExtract(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };
    /** Menu values travel as shorts, so each takes two. */
    protected final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            int value = switch (index / 2) {
                case VALUE_HEAT -> heat;
                case VALUE_OUTPUT -> output;
                case VALUE_ACTIVE -> active ? 1 : 0;
                default -> menuValue(index / 2);
            };
            return index % 2 == 0 ? value & 0xFFFF : value >>> 16;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return menuValues() * 2;
        }
    };

    protected AbstractHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount) {
        super(type, pos, blockState, slotCount);
    }

    /** How many values the menu gets, with those that all heaters have. */
    protected int menuValues() {
        return FIRST_OWN_VALUE;
    }

    protected int menuValue(int index) {
        return 0;
    }

    public final boolean isActive() {
        return active;
    }

    protected final void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            syncToClients();
        }
    }

    public final void tick() {
        serverTick();
        setChanged();
        if (level.getGameTime() % SYNC_INTERVAL == 0 && (heat != syncedHeat || output != syncedOutput)) {
            syncToClients();
        }
    }

    protected abstract void serverTick();

    public void clientTick() {
    }

    protected final void coolDown() {
        heat = Math.max(heat - Math.max(heat / 1000, 1), 0);
    }

    /** Takes all heat from the heater below and keeps a part of it. */
    protected final void pullHeat(double efficiency, int limit) {
        HeatSource source = HeatSource.below(level, worldPosition);
        if (source != null) {
            int pulled = Math.max(Math.min(source.getHeatStored(), limit - heat), 0);
            heat += (int) (pulled * efficiency);
            source.useUpHeat(pulled);
        }
    }

    @Override
    public final int getHeatStored() {
        return heat;
    }

    @Override
    public final void useUpHeat(int used) {
        heat = Math.max(0, heat - used);
    }

    /** Whether pipes and hoppers may empty this slot. */
    protected boolean canExtract(int slot) {
        return false;
    }

    @Nullable
    public IItemHandler getItemHandler() {
        return slotCount == 0 ? null : itemHandler;
    }

    @Nullable
    public IFluidHandler getFluidHandler() {
        return null;
    }

    @Nullable
    public IEnergyStorage getEnergyStorage() {
        return null;
    }

    @Override
    public final List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(String.format("%,d TU", heat)));
        addLookInfo(lines);
        return lines;
    }

    protected void addLookInfo(List<Component> lines) {
        lines.add(outgoing(String.format("%,d TU/t", output)));
    }

    protected static MutableComponent incoming(String text) {
        return Component.literal("-> ").withStyle(ChatFormatting.GREEN).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    protected static MutableComponent outgoing(String text) {
        return Component.literal("<- ").withStyle(ChatFormatting.RED).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    protected final void syncToClients() {
        if (level != null && !level.isClientSide) {
            syncedHeat = heat;
            syncedOutput = output;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("active", active);
        tag.putInt("heat", heat);
        tag.putInt("output", output);
        saveClientData(tag);
        return tag;
    }

    /** What the client needs besides the heat; {@link #loadHeaterData} reads it back. */
    protected void saveClientData(CompoundTag tag) {
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected final void loadMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        active = tag.getBoolean("active");
        heat = tag.getInt("heat");
        output = tag.getInt("output");
        loadHeaterData(tag, registries);
    }

    @Override
    protected final void saveMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        saveHeaterData(tag, registries);
    }

    protected void loadHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    protected void saveHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
    }
}
