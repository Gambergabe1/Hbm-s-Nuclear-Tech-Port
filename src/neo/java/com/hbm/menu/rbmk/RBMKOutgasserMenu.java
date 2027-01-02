package com.hbm.menu.rbmk;

import com.hbm.blockentity.rbmk.RBMKOutgasserBlockEntity;
import com.hbm.menu.AbstractMachineMenu;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public final class RBMKOutgasserMenu extends AbstractMachineMenu {
    public RBMKOutgasserMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(RBMKOutgasserBlockEntity.SLOT_COUNT), new SimpleContainerData(RBMKOutgasserBlockEntity.DATA_COUNT));
    }

    public RBMKOutgasserMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(HbmMenuTypes.RBMK_OUTGASSER.get(), containerId, inventory, container, RBMKOutgasserBlockEntity.SLOT_COUNT, data, RBMKOutgasserBlockEntity.DATA_COUNT);
        addSlot(new Slot(container, RBMKOutgasserBlockEntity.SLOT_INPUT, 48, 53));
        addSlot(new OutputSlot(container, RBMKOutgasserBlockEntity.SLOT_OUTPUT, 112, 53));
        addPlayerInventorySlots(8, 104);
        addDataSlots(data);
    }

    private int wideValue(int index) {
        return getDataValue(index) & 0xFFFF | getDataValue(index + 1) << 16;
    }

    public int getProgress() {
        return wideValue(0);
    }

    public int getRequiredFlux() {
        return wideValue(2);
    }

    public FluidStack getGas() {
        int amount = wideValue(5);
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(BuiltInRegistries.FLUID.byId(getDataValue(4)), amount);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return RBMKOutgasserBlockEntity.isIngredient(playerInventory.player.level(), stack)
            ? moveToSingleSlot(stack, RBMKOutgasserBlockEntity.SLOT_INPUT)
            : moveWithinPlayerInventory(stack, index);
    }
}
