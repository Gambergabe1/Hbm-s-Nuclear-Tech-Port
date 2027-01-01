package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractOilDrillBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** For the derrick and the pumpjack. */
public final class OilDrillMenu extends AbstractPoweredMachineMenu {
    public OilDrillMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(AbstractOilDrillBlockEntity.SLOT_COUNT), new SimpleContainerData(AbstractOilDrillBlockEntity.dataCount(2)));
    }

    public OilDrillMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.OIL_DRILL.get(), containerId, playerInventory, container, AbstractOilDrillBlockEntity.SLOT_COUNT, data, 2, HbmBlocks.MACHINE_WELL, HbmBlocks.MACHINE_PUMPJACK);
        addSlot(new FilteredSlot(container, AbstractOilDrillBlockEntity.SLOT_BATTERY, 44, 54, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FluidContainerSlot(container, AbstractOilDrillBlockEntity.SLOT_OIL_CONTAINER, 134, 18));
        addSlot(new OutputSlot(container, AbstractOilDrillBlockEntity.SLOT_OIL_FILLED, 134, 54));
        addSlot(new FluidContainerSlot(container, AbstractOilDrillBlockEntity.SLOT_GAS_CONTAINER, 134, 72));
        addSlot(new OutputSlot(container, AbstractOilDrillBlockEntity.SLOT_GAS_FILLED, 134, 108));
        addSlot(new FilteredSlot(container, AbstractOilDrillBlockEntity.SLOT_IGNITER, 8, 90, stack -> stack.is(HbmItems.FUSE.get())));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    /** 0 while the drill works, 1 if something stops it and 2 once it is done. */
    public int getStatus() {
        return getOption() & 3;
    }

    /** 0 if there is no gas, 1 if there is and 2 if it is being burned. */
    public int getGasStatus() {
        return getOption() >> 2;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
