package com.hbm.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;


public abstract class AbstractMachineBlockEntity extends BaseContainerBlockEntity {
    protected final int slotCount;
    protected NonNullList<ItemStack> items;

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount) {
        super(type, pos, blockState);
        this.slotCount = Math.max(0, slotCount);
        this.items = NonNullList.withSize(this.slotCount, ItemStack.EMPTY);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return slotCount;
    }

    @Override
    public boolean stillValid(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(
            worldPosition.getX() + 0.5D,
            worldPosition.getY() + 0.5D,
            worldPosition.getZ() + 0.5D
        ) <= 64.0D;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        loadSharedMachineData(tag, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        saveSharedMachineData(tag, registries);
    }

    protected void loadSharedMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        loadMachineData(tag, registries);
    }

    protected void saveSharedMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        saveMachineData(tag, registries);
    }

    protected void loadMachineData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    protected void saveMachineData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    protected final boolean canMergeResultIntoSlot(int slot, ItemStack result) {
        if (slot < 0 || slot >= items.size() || result.isEmpty()) {
            return false;
        }

        ItemStack output = items.get(slot);
        if (output.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(output, result)) {
            return false;
        }
        return output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    protected final void mergeResultIntoSlot(int slot, ItemStack result) {
        if (!canMergeResultIntoSlot(slot, result)) {
            return;
        }

        ItemStack output = items.get(slot);
        if (output.isEmpty()) {
            items.set(slot, result.copy());
        } else {
            output.grow(result.getCount());
        }
    }

    protected final boolean canMergeResultIntoRange(int startInclusive, int endExclusive, ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }

        for (int slot = Math.max(0, startInclusive); slot < Math.min(items.size(), endExclusive); slot++) {
            if (canMergeResultIntoSlot(slot, result)) {
                return true;
            }
        }

        return false;
    }

    protected final boolean mergeResultIntoRange(int startInclusive, int endExclusive, ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }

        for (int slot = Math.max(0, startInclusive); slot < Math.min(items.size(), endExclusive); slot++) {
            if (!canMergeResultIntoSlot(slot, result)) {
                continue;
            }

            mergeResultIntoSlot(slot, result);
            return true;
        }

        return false;
    }

    /** Pours a container from the input slot into the tank and moves it to the output slot once it is empty. */
    protected final boolean emptyContainerSlot(int inputSlot, int outputSlot, IFluidHandler tank) {
        return moveFluid(inputSlot, outputSlot, tank, false);
    }

    /** Fills a container from the input slot with the tank's fluid and moves it to the output slot once it is full. */
    protected final boolean fillContainerSlot(int inputSlot, int outputSlot, IFluidHandler tank) {
        return moveFluid(inputSlot, outputSlot, tank, true);
    }

    /** Containers that are stacked have to be filled or emptied in one go, as half full ones do not stack. */
    private boolean moveFluid(int inputSlot, int outputSlot, IFluidHandler tank, boolean fill) {
        ItemStack input = items.get(inputSlot);
        IFluidHandlerItem container = input.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
        if (container == null) {
            return false;
        }
        FluidStack moved = fill
            ? FluidUtil.tryFluidTransfer(container, tank, Integer.MAX_VALUE, false)
            : FluidUtil.tryFluidTransfer(tank, container, Integer.MAX_VALUE, false);
        for (int i = 0; !fill && moved.isEmpty() && i < tank.getTanks(); i++) {
            // Some containers have to be asked for a certain fluid.
            FluidStack wanted = tank.getFluidInTank(i);
            moved = wanted.isEmpty() ? FluidStack.EMPTY : FluidUtil.tryFluidTransfer(tank, container, wanted.copyWithAmount(Integer.MAX_VALUE), false);
        }
        if (moved.isEmpty()) {
            return false;
        }
        // The container is a copy, so nothing is lost if the result does not fit.
        boolean done;
        if (fill) {
            container.fill(moved, IFluidHandler.FluidAction.EXECUTE);
            done = container.fill(moved.copyWithAmount(Integer.MAX_VALUE), IFluidHandler.FluidAction.SIMULATE) == 0;
        } else {
            container.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            done = container.drain(moved.copyWithAmount(Integer.MAX_VALUE), IFluidHandler.FluidAction.SIMULATE).isEmpty();
        }
        ItemStack result = container.getContainer();
        if (done ? !result.isEmpty() && !canMergeResultIntoSlot(outputSlot, result) : input.getCount() > 1) {
            return false;
        }
        if (fill) {
            tank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
        } else {
            tank.fill(moved, IFluidHandler.FluidAction.EXECUTE);
        }
        if (done) {
            input.shrink(1);
            mergeResultIntoSlot(outputSlot, result);
        } else {
            items.set(inputSlot, result);
        }
        return true;
    }
}
