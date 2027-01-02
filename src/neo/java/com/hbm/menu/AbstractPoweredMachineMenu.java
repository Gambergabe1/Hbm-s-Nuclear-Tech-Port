package com.hbm.menu;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.function.Supplier;

/** Reads the values that {@link AbstractPoweredMachineBlockEntity} sends. */
public abstract class AbstractPoweredMachineMenu extends AbstractMachineMenu {
    /** What is added to the player's own reach, as vanilla does for containers. */
    private static final double REACH = 4.0D;

    private final List<Supplier<? extends Block>> blocks;

    @SafeVarargs
    protected AbstractPoweredMachineMenu(
        MenuType<?> type,
        int containerId,
        Inventory playerInventory,
        Container container,
        int slotCount,
        ContainerData data,
        int tanks,
        Supplier<? extends Block>... blocks
    ) {
        super(type, containerId, playerInventory, container, slotCount, data, AbstractPoweredMachineBlockEntity.dataCount(tanks));
        this.blocks = List.of(blocks);
    }

    /** Large machines stay open as long as the player is near any part of them. */
    @Override
    public final boolean stillValid(Player player) {
        if (container instanceof BlockEntity machine && machine.getBlockState().getBlock() instanceof AbstractMultiblockMachineBlock block) {
            return !machine.isRemoved() && blocks.stream().anyMatch(valid -> valid.get() == block)
                && player.canInteractWithEntity(block.boundsInWorld(machine.getBlockState(), machine.getBlockPos()), REACH);
        }
        return blocks.stream().anyMatch(block -> isMachineStillValid(player, block.get()));
    }

    public final int getPower() {
        return getDataValue(0) & 0xFFFF | getDataValue(1) << 16;
    }

    public final int getMaxPower() {
        return Math.max(1, getDataValue(5) & 0xFFFF | getDataValue(6) << 16);
    }

    public final boolean isActive() {
        return getDataValue(4) != 0;
    }

    public final int getOption() {
        return getDataValue(7) & 0xFFFF;
    }

    public final int getProgressScaled(int pixels) {
        return getDataValue(4) == 0 ? 0 : Math.min(pixels, getDataValue(2) * pixels / Math.max(1, getDataValue(3)));
    }

    public final FluidStack getFluid(int tank) {
        int index = AbstractPoweredMachineBlockEntity.DATA_COUNT + 3 * tank;
        var fluid = BuiltInRegistries.FLUID.byId(getDataValue(index));
        int amount = getDataValue(index + 1) & 0xFFFF | getDataValue(index + 2) << 16;
        return amount <= 0 || fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    /** Moves the stack to the first slots of the machine that take it. */
    protected final boolean moveToFittingSlot(ItemStack stack) {
        boolean moved = false;
        for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
            moved |= slots.get(slot).mayPlace(stack) && moveToSingleSlot(stack, slot);
        }
        return moved;
    }

    protected final boolean moveToBatterySlot(ItemStack stack) {
        return slots.get(AbstractPoweredMachineBlockEntity.SLOT_BATTERY).mayPlace(stack)
            && moveToSingleSlot(stack, AbstractPoweredMachineBlockEntity.SLOT_BATTERY);
    }
}
