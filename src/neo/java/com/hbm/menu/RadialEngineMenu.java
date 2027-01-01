package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.RadialEngineBlockEntity;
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

public final class RadialEngineMenu extends AbstractPoweredMachineMenu {
    public RadialEngineMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RadialEngineBlockEntity.SLOT_COUNT), new SimpleContainerData(RadialEngineBlockEntity.dataCount(1)));
    }

    public RadialEngineMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_SELENIUM.get(), containerId, playerInventory, container, RadialEngineBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_SELENIUM);
        addSlot(new FilteredSlot(container, RadialEngineBlockEntity.SLOT_BATTERY, 116, 90, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, RadialEngineBlockEntity.SLOT_DRAIN, 80, 18));
        addSlot(new OutputSlot(container, RadialEngineBlockEntity.SLOT_DRAINED, 80, 54));
        for (int piston = 0; piston < RadialEngineBlockEntity.MAX_PISTONS; piston++) {
            addSlot(new FilteredSlot(container, RadialEngineBlockEntity.FIRST_PISTON_SLOT + piston, 8 + piston % 3 * 18, 18 + piston / 3 * 18, stack -> stack.is(HbmItems.PISTON_SELENIUM.get())));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public boolean isRunning() {
        return getDataValue(4) != 0;
    }

    public int getPistons() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
