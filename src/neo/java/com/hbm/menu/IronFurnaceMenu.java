package com.hbm.menu;

import com.hbm.blockentity.furnace.IronFurnaceBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.machine.Smelting;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.menu.slot.SingleItemSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class IronFurnaceMenu extends AbstractPoweredMachineMenu {
    private final ContainerData fuelData;

    public IronFurnaceMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(IronFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(IronFurnaceBlockEntity.dataCount(0)),
            new SimpleContainerData(IronFurnaceBlockEntity.FUEL_DATA_COUNT)
        );
    }

    public IronFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, ContainerData fuelData) {
        super(HbmMenuTypes.FURNACE_IRON.get(), containerId, playerInventory, container, IronFurnaceBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.FURNACE_IRON);
        this.fuelData = fuelData;
        addSlot(new FilteredSlot(container, IronFurnaceBlockEntity.SLOT_INPUT, 53, 17, stack -> Smelting.canSmelt(playerInventory.player.level(), stack)));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, IronFurnaceBlockEntity.FIRST_FUEL_SLOT + i, 53 + i * 18, 53, stack -> HbmDataMaps.ironFurnaceBurnTime(stack) > 0));
        }
        addSlot(new OutputSlot(container, IronFurnaceBlockEntity.SLOT_OUTPUT, 125, 35));
        addSlot(new SingleItemSlot(container, IronFurnaceBlockEntity.SLOT_UPGRADE, 17, 35, MachineUpgrades.SPEED::matches));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
        addDataSlots(fuelData);
    }

    /** For how many seconds the fuel lasts. */
    public int getBurnSeconds() {
        return fuelData.get(0);
    }

    public int getBurnScaled(int pixels) {
        return fuelData.get(1) <= 0 ? 0 : Math.min(pixels, fuelData.get(0) * pixels / fuelData.get(1));
    }

    public int getDuration() {
        return getDataValue(3);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
