package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.TurbofanBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.menu.slot.SingleItemSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class TurbofanMenu extends AbstractPoweredMachineMenu {
    public TurbofanMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(TurbofanBlockEntity.SLOT_COUNT), new SimpleContainerData(TurbofanBlockEntity.dataCount(1)));
    }

    public TurbofanMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_TURBOFAN.get(), containerId, playerInventory, container, TurbofanBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_TURBOFAN);
        addSlot(new FilteredSlot(container, TurbofanBlockEntity.SLOT_BATTERY, 143, 71, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, TurbofanBlockEntity.SLOT_DRAIN, 17, 17));
        addSlot(new OutputSlot(container, TurbofanBlockEntity.SLOT_DRAINED, 17, 53));
        addSlot(new SingleItemSlot(container, TurbofanBlockEntity.SLOT_UPGRADE, 98, 71, MachineUpgrades.AFTERBURN::matches));
        addPlayerInventorySlots(8, 121);
        addDataSlots(data);
    }

    /** The stage that is installed, or 0. */
    public int getAfterburner() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
