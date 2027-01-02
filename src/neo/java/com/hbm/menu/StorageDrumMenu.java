package com.hbm.menu;

import com.hbm.blockentity.StorageDrumBlockEntity;
import com.hbm.menu.slot.SingleItemSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class StorageDrumMenu extends AbstractPoweredMachineMenu {
    public StorageDrumMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(StorageDrumBlockEntity.SLOT_COUNT), new SimpleContainerData(StorageDrumBlockEntity.dataCount(2)));
    }

    public StorageDrumMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_STORAGE_DRUM.get(), containerId, playerInventory, container, StorageDrumBlockEntity.SLOT_COUNT, data, 2, HbmBlocks.MACHINE_STORAGE_DRUM);
        int slot = 0;
        for (int row = 0; row < 6; row++) {
            for (int column = 0; column < 6; column++) {
                // A square without its corners.
                if (Math.min(row, 5 - row) + Math.min(column, 5 - column) > 1) {
                    addSlot(new SingleItemSlot(
                        container, slot++, 35 + 18 * column, 24 + 18 * row,
                        stack -> StorageDrumBlockEntity.accepts(playerInventory.player.level(), stack)
                    ));
                }
            }
        }
        addPlayerInventorySlots(8, 155);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
