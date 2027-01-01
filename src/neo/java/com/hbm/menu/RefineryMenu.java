package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.RefineryBlockEntity;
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

public final class RefineryMenu extends AbstractPoweredMachineMenu {
    public RefineryMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RefineryBlockEntity.SLOT_COUNT), new SimpleContainerData(RefineryBlockEntity.dataCount(1 + RefineryBlockEntity.PRODUCTS)));
    }

    public RefineryMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_REFINERY.get(), containerId, playerInventory, container, RefineryBlockEntity.SLOT_COUNT, data, 1 + RefineryBlockEntity.PRODUCTS, HbmBlocks.MACHINE_REFINERY);
        addSlot(new FilteredSlot(container, RefineryBlockEntity.SLOT_BATTERY, 8, 90, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FluidContainerSlot(container, RefineryBlockEntity.SLOT_DRAIN, 35, 90));
        addSlot(new OutputSlot(container, RefineryBlockEntity.SLOT_DRAINED, 35, 108));
        for (int i = 0; i < RefineryBlockEntity.PRODUCTS; i++) {
            addSlot(new FluidContainerSlot(container, RefineryBlockEntity.FILL_START + 2 * i, 80 + 18 * i, 90));
            addSlot(new OutputSlot(container, RefineryBlockEntity.FILL_START + 2 * i + 1, 80 + 18 * i, 108));
        }
        addSlot(new OutputSlot(container, RefineryBlockEntity.SLOT_BYPRODUCT, 152, 36));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
