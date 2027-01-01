package com.hbm.menu.heater;

import java.util.List;
import java.util.function.Supplier;

import com.hbm.blockentity.heater.AbstractHeaterBlockEntity;
import com.hbm.menu.AbstractMachineMenu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/** Reads the values that {@link AbstractHeaterBlockEntity} sends. */
public abstract class AbstractHeaterMenu extends AbstractMachineMenu {
    private final List<Supplier<? extends Block>> blocks;

    @SafeVarargs
    protected AbstractHeaterMenu(
        MenuType<?> type, int containerId, Inventory playerInventory, Container container, int slotCount,
        ContainerData data, int values, Supplier<? extends Block>... blocks
    ) {
        super(type, containerId, playerInventory, container, slotCount, data, values * 2);
        this.blocks = List.of(blocks);
    }

    @Override
    public final boolean stillValid(Player player) {
        return blocks.stream().anyMatch(block -> isMachineStillValid(player, block.get()));
    }

    public final int value(int index) {
        return getDataValue(index * 2) & 0xFFFF | getDataValue(index * 2 + 1) << 16;
    }

    public final int getHeat() {
        return value(AbstractHeaterBlockEntity.VALUE_HEAT);
    }

    public final int getOutput() {
        return value(AbstractHeaterBlockEntity.VALUE_OUTPUT);
    }

    public final boolean isActive() {
        return value(AbstractHeaterBlockEntity.VALUE_ACTIVE) != 0;
    }

    /** A fluid from two values, its id and its amount. */
    protected final FluidStack fluid(int index) {
        var fluid = BuiltInRegistries.FLUID.byId(value(index));
        int amount = value(index + 1);
        return amount <= 0 || fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        boolean moved = false;
        for (int slot = 0; slot < container.getContainerSize() && !stack.isEmpty(); slot++) {
            moved |= slots.get(slot).mayPlace(stack) && moveToSingleSlot(stack, slot);
        }
        return moved || moveWithinPlayerInventory(stack, index);
    }
}
