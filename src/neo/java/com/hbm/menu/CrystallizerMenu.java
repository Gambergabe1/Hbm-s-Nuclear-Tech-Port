package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.CrystallizerBlockEntity;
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

public final class CrystallizerMenu extends AbstractPoweredMachineMenu {
    public CrystallizerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CrystallizerBlockEntity.SLOT_COUNT), new SimpleContainerData(CrystallizerBlockEntity.dataCount(1)));
    }

    public CrystallizerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_CRYSTALLIZER.get(), containerId, playerInventory, container, CrystallizerBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_CRYSTALLIZER);
        addSlot(new FilteredSlot(container, CrystallizerBlockEntity.SLOT_BATTERY, 152, 72, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(
            container, CrystallizerBlockEntity.SLOT_INPUT, 62, 45,
            stack -> CrystallizerBlockEntity.isIngredient(playerInventory.player.level(), stack)
        ));
        addSlot(new FluidContainerSlot(container, CrystallizerBlockEntity.SLOT_DRAIN, 17, 18));
        addSlot(new OutputSlot(container, CrystallizerBlockEntity.SLOT_OUTPUT, 113, 45));
        addSlot(new OutputSlot(container, CrystallizerBlockEntity.SLOT_DRAINED, 17, 72));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, CrystallizerBlockEntity.UPGRADE_START + i, 80 + i * 18, 18, CrystallizerBlockEntity::isUpgrade));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToBatterySlot(stack)
            || moveToRange(stack, CrystallizerBlockEntity.SLOT_INPUT, CrystallizerBlockEntity.SLOT_OUTPUT)
            || moveToRange(stack, CrystallizerBlockEntity.UPGRADE_START, CrystallizerBlockEntity.SLOT_COUNT);
    }
}
