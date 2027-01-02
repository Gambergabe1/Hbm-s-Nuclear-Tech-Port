package com.hbm.menu;

import com.hbm.blockentity.furnace.ArcFurnaceBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.slot.BatteryInputSlot;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.menu.slot.SingleItemSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmTags;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class ArcFurnaceMenu extends AbstractPoweredMachineMenu {
    public ArcFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(ArcFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(ArcFurnaceBlockEntity.dataCount(0)));
    }

    public ArcFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_ARC_FURNACE.get(), containerId, playerInventory, container, ArcFurnaceBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_ARC_FURNACE);
        addSlot(new BatteryInputSlot(container, ArcFurnaceBlockEntity.SLOT_BATTERY, 8, 53));
        addSlot(new FilteredSlot(container, ArcFurnaceBlockEntity.SLOT_INPUT, 56, 17, stack -> Smelting.canSmelt(playerInventory.player.level(), stack)));
        addSlot(new OutputSlot(container, ArcFurnaceBlockEntity.SLOT_OUTPUT, 116, 35));
        for (int i = 0; i < 3; i++) {
            addSlot(new SingleItemSlot(container, ArcFurnaceBlockEntity.FIRST_ELECTRODE_SLOT + i, 38 + i * 18, 53, stack -> stack.is(HbmTags.ARC_ELECTRODES)));
        }
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
