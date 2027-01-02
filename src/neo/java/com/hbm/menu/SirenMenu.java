package com.hbm.menu;

import com.hbm.blockentity.SirenBlockEntity;
import com.hbm.item.SirenTrackItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class SirenMenu extends AbstractMachineMenu {
    public SirenMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SirenBlockEntity.SLOT_COUNT));
    }

    public SirenMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.MACHINE_SIREN.get(), containerId, playerInventory, container, SirenBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        addSlot(new FilteredSlot(container, 0, 8, 35, stack -> stack.getItem() instanceof SirenTrackItem));
        addPlayerInventorySlots(8, 84);
    }

    public ItemStack cassette() {
        return container.getItem(0);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return stack.getItem() instanceof SirenTrackItem && moveToSingleSlot(stack, 0) || moveWithinPlayerInventory(stack, index);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
