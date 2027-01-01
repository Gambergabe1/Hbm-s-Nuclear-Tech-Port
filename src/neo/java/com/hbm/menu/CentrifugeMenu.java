package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.CentrifugeBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class CentrifugeMenu extends AbstractPoweredMachineMenu {
    public CentrifugeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CentrifugeBlockEntity.SLOT_COUNT), new SimpleContainerData(CentrifugeBlockEntity.DATA_COUNT));
    }

    public CentrifugeMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_CENTRIFUGE.get(), containerId, playerInventory, container, CentrifugeBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_CENTRIFUGE);
        addSlot(new FilteredSlot(container, CentrifugeBlockEntity.SLOT_BATTERY, 9, 50, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new Slot(container, CentrifugeBlockEntity.SLOT_INPUT, 36, 50));
        for (int i = 0; i < 4; i++) {
            addSlot(new OutputSlot(container, CentrifugeBlockEntity.OUTPUT_START + i, 63 + i * 20, 50));
        }
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, CentrifugeBlockEntity.UPGRADE_START + i, 149, 22 + i * 18, MachineUpgrades::isUpgrade));
        }
        addPlayerInventorySlots(8, 104);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        if (MachineUpgrades.isUpgrade(stack) && moveToRange(stack, CentrifugeBlockEntity.UPGRADE_START, CentrifugeBlockEntity.SLOT_COUNT)) {
            return true;
        }
        return moveToBatterySlot(stack) || moveToSingleSlot(stack, CentrifugeBlockEntity.SLOT_INPUT);
    }
}
