package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.PlasmaHeaterBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class PlasmaHeaterMenu extends AbstractPoweredMachineMenu {
    private static final int TANKS = 3;

    public PlasmaHeaterMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(PlasmaHeaterBlockEntity.SLOT_COUNT),
            new SimpleContainerData(PlasmaHeaterBlockEntity.dataCount(TANKS))
        );
    }

    public PlasmaHeaterMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.PLASMA_HEATER.get(), containerId, playerInventory, container, PlasmaHeaterBlockEntity.SLOT_COUNT, data, TANKS,
            HbmBlocks.PLASMA_HEATER
        );
        addSlot(new FilteredSlot(container, PlasmaHeaterBlockEntity.SLOT_BATTERY, 8, 53, HbmEnergyHelper::canDischargeIntoMachine));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToBatterySlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
