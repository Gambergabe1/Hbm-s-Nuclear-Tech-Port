package com.hbm.menu;

import com.hbm.blockentity.furnace.NuclearFurnaceBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class NuclearFurnaceMenu extends AbstractPoweredMachineMenu {
    public NuclearFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(NuclearFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(NuclearFurnaceBlockEntity.dataCount(0)));
    }

    public NuclearFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_NUKE_FURNACE.get(), containerId, playerInventory, container, NuclearFurnaceBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_NUKE_FURNACE);
        addSlot(new FilteredSlot(container, NuclearFurnaceBlockEntity.SLOT_FUEL, 56, 53, stack -> NuclearFurnaceBlockEntity.operations(stack) > 0));
        addSlot(new FilteredSlot(container, NuclearFurnaceBlockEntity.SLOT_INPUT, 56, 17, stack -> Smelting.canSmelt(playerInventory.player.level(), stack)));
        addSlot(new OutputSlot(container, NuclearFurnaceBlockEntity.SLOT_OUTPUT, 116, 35));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    /** How many items can still be smelted. */
    public int getOperations() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
