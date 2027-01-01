package com.hbm.blockentity;

import com.hbm.api.block.LookInfo;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidProcessRecipe;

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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/** Splits fluids without power and without a menu. It works on whatever it is filled with. */
public abstract class AbstractFluidTowerBlockEntity extends BlockEntity implements LookInfo {
    protected static final int TANK_CAPACITY = 4_000;
    private static final int WORK_INTERVAL = 20;
    private static final int PUMP_INTERVAL = 10;

    private final FluidProcessRecipe.Kind kind;
    protected final HbmFluidTank input;
    protected final List<HbmFluidTank> inputs = new ArrayList<>();
    protected final List<HbmFluidTank> outputs = new ArrayList<>();
    private final IFluidHandler fluidHandler = new MachineFluidHandler(inputs, outputs);
    private boolean changedSinceSync;

    protected AbstractFluidTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, FluidProcessRecipe.Kind kind) {
        super(type, pos, blockState);
        this.kind = kind;
        input = new HbmFluidTank(TANK_CAPACITY, fluid -> kind.find(level, fluid) != null).setRemainder(100).setChangeListener(this::onTankChanged);
        inputs.add(input);
        for (int i = 0; i < kind.maxResults; i++) {
            outputs.add(new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::onTankChanged));
        }
    }

    protected final void onTankChanged() {
        changedSinceSync = true;
        setChanged();
    }

    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    protected abstract List<MachinePort> ports();

    /** Runs the recipe, which has enough fluid and space, as often as the tower does in one second. */
    protected abstract void process(FluidProcessRecipe recipe);

    public void serverTick() {
        if (level.getGameTime() % WORK_INTERVAL == 0) {
            FluidProcessRecipe recipe = kind.find(level, input.getFluid());
            if (recipe != null && canRun(recipe)) {
                process(recipe);
            }
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            outputs.forEach(tank -> MachinePort.pushFluid(level, worldPosition, facing, ports(), tank));
            if (changedSinceSync) {
                changedSinceSync = false;
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    protected boolean canRun(FluidProcessRecipe recipe) {
        return recipe.fluid().test(input.getFluid()) && recipe.fits(outputs);
    }

    @Override
    public final List<Component> getLookInfo() {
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
        return saveWithoutMetadata(registries);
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
    }
}
