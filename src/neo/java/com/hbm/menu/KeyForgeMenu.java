package com.hbm.menu;

import com.hbm.blockentity.KeyForgeBlockEntity;
import com.hbm.item.KeyItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class KeyForgeMenu extends AbstractMachineMenu {
    public KeyForgeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(KeyForgeBlockEntity.SLOT_COUNT));
    }

    public KeyForgeMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.MACHINE_KEYFORGE.get(), containerId, playerInventory, container, KeyForgeBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int slot = 0; slot < KeyForgeBlockEntity.SLOT_COUNT; slot++) {
            addSlot(new FilteredSlot(container, slot, 44 + slot * 36, 35, KeyItem::canChangePins));
        }
        addPlayerInventorySlots(8, 84);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return KeyItem.canChangePins(stack) && moveToRange(stack, 0, KeyForgeBlockEntity.SLOT_COUNT) || moveWithinPlayerInventory(stack, index);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
