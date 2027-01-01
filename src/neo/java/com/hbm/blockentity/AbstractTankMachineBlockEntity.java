package com.hbm.blockentity;

import com.hbm.api.block.LookInfo;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** A machine that has tanks but neither slots nor a menu; looking at it shows what is in the tanks. */
public abstract class AbstractTankMachineBlockEntity extends BlockEntity implements LookInfo {
    private static final int SYNC_INTERVAL = 10;

    protected final List<HbmFluidTank> inputs = new ArrayList<>();
    protected final List<HbmFluidTank> outputs = new ArrayList<>();
    private final IFluidHandler fluidHandler = new MachineFluidHandler(inputs, outputs);
    private boolean active;
    private boolean changedSinceSync;

    protected AbstractTankMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    /** Has to be called whenever something changes that clients show. */
    protected final void onTankChanged() {
        changedSinceSync = true;
        setChanged();
    }

    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Nullable
    public IEnergyStorage getEnergyStorage() {
        return null;
    }

    /** Whether it works right now; known to clients too. */
    public final boolean isActive() {
        return active;
    }

    protected final void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            syncToClients();
        }
    }

    protected final Direction facing() {
        return getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
    }

    public final void tick() {
        serverTick();
        if (changedSinceSync && level.getGameTime() % SYNC_INTERVAL == 0) {
            syncToClients();
        }
    }

    protected abstract void serverTick();

    public void clientTick() {
    }

    private void syncToClients() {
        changedSinceSync = false;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        inputs.forEach(tank -> addLine(lines, tank, "-> ", ChatFormatting.GREEN));
        outputs.forEach(tank -> addLine(lines, tank, "<- ", ChatFormatting.RED));
        if (lines.isEmpty()) {
            lines.add(Component.translatable("hbm.fluid.empty"));
        }
        return lines;
    }

    private static void addLine(List<Component> lines, HbmFluidTank tank, String arrow, ChatFormatting color) {
        if (!tank.isEmpty()) {
            lines.add(Component.empty()
                .append(Component.literal(arrow).withStyle(color))
                .append(tank.getFluid().getHoverName())
                .append(": " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB"));
        }
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putBoolean("active", active);
        return tag;
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected final void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int i = 0; i < inputs.size(); i++) {
            tag.put("input" + i, inputs.get(i).save(registries, new CompoundTag()));
        }
        for (int i = 0; i < outputs.size(); i++) {
            tag.put("output" + i, outputs.get(i).save(registries, new CompoundTag()));
        }
        saveMachineData(tag);
    }

    @Override
    protected final void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < inputs.size(); i++) {
            inputs.get(i).load(registries, tag.getCompound("input" + i));
        }
        for (int i = 0; i < outputs.size(); i++) {
            outputs.get(i).load(registries, tag.getCompound("output" + i));
        }
        active = tag.getBoolean("active");
        loadMachineData(tag);
    }

    /** What there is to save besides the tanks; clients get it too. */
    protected void saveMachineData(CompoundTag tag) {
    }

    protected void loadMachineData(CompoundTag tag) {
    }
}
