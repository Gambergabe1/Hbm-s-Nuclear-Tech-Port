package com.hbm.menu;

import com.hbm.blockentity.RTGBlockEntity;
import com.hbm.item.RTGPelletItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class RTGMenu extends AbstractPoweredMachineMenu {
    private static final int COLUMNS = 5;

    public RTGMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RTGBlockEntity.SLOT_COUNT), new SimpleContainerData(RTGBlockEntity.dataCount(0)));
    }

    public RTGMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_RTG_GREY.get(), containerId, playerInventory, container, RTGBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_RTG_GREY);
        for (int slot = 0; slot < RTGBlockEntity.SLOT_COUNT; slot++) {
            addSlot(new FilteredSlot(container, slot, 26 + slot % COLUMNS * 18, 22 + slot / COLUMNS * 18, stack -> stack.getItem() instanceof RTGPelletItem));
        }
        addPlayerInventorySlots(8, 94);
        addDataSlots(data);
    }

    public int getHeat() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
