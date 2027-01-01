package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.DieselGeneratorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DieselGeneratorMenu extends AbstractPoweredMachineMenu {
    public DieselGeneratorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(DieselGeneratorBlockEntity.SLOT_COUNT), new SimpleContainerData(DieselGeneratorBlockEntity.dataCount(1)));
    }

    public DieselGeneratorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_DIESEL.get(), containerId, playerInventory, container, DieselGeneratorBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_DIESEL);
        addSlot(new FilteredSlot(container, DieselGeneratorBlockEntity.SLOT_BATTERY, 116, 53, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, DieselGeneratorBlockEntity.SLOT_DRAIN, 44, 17));
        addSlot(new OutputSlot(container, DieselGeneratorBlockEntity.SLOT_DRAINED, 44, 53));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public boolean isRunning() {
        return getDataValue(4) != 0;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
