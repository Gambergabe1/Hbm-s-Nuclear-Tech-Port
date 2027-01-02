package com.hbm.menu;

import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.satellite.Satellite;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class SatelliteDockMenu extends AbstractMachineMenu {
    public SatelliteDockMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SatelliteDockBlockEntity.SLOT_COUNT));
    }

    public SatelliteDockMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.SAT_DOCK.get(), containerId, playerInventory, container, SatelliteDockBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int slot = 0; slot < SatelliteDockBlockEntity.STORAGE_SIZE; slot++) {
            addSlot(new FilteredSlot(container, slot, 62 + slot % 5 * 18, 17 + slot / 5 * 18, stack -> false));
        }
        addSlot(new FilteredSlot(container, SatelliteDockBlockEntity.SLOT_CHIP, 26, 35, Satellite::isChip));
        addPlayerInventorySlots(8, 86);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return Satellite.isChip(stack) && moveToSingleSlot(stack, SatelliteDockBlockEntity.SLOT_CHIP) || moveWithinPlayerInventory(stack, index);
    }
}
