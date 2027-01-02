package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.RadiationEngineBlockEntity;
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

public final class RadiationEngineMenu extends AbstractPoweredMachineMenu {
    public RadiationEngineMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RadiationEngineBlockEntity.SLOT_COUNT), new SimpleContainerData(RadiationEngineBlockEntity.dataCount(0)));
    }

    public RadiationEngineMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_RADGEN.get(), containerId, playerInventory, container, RadiationEngineBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_RADGEN);
        addSlot(new FilteredSlot(container, RadiationEngineBlockEntity.SLOT_BATTERY, 125, 53, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FilteredSlot(container, RadiationEngineBlockEntity.SLOT_INPUT, 17, 17, stack -> RadiationEngineBlockEntity.fuelValue(stack) > 0));
        addSlot(new OutputSlot(container, RadiationEngineBlockEntity.SLOT_REMAINDER, 17, 53));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public int getFuel() {
        return getDataValue(2);
    }

    /** In HE per tick. */
    public int getStrength() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
