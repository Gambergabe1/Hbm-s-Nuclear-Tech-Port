package com.hbm.menu.heater;

import com.hbm.blockentity.heater.FireboxBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;

/** For the firebox and the heating oven. */
public final class FireboxMenu extends AbstractHeaterMenu {
    private FireboxMenu(MenuType<?> type, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(type, containerId, playerInventory, container, FireboxBlockEntity.SLOT_COUNT, data, FireboxBlockEntity.VALUES, HbmBlocks.HEATER_FIREBOX, HbmBlocks.HEATER_OVEN);
        container.startOpen(playerInventory.player);
        addSlot(new FilteredSlot(container, 0, 44, 27, stack -> HbmDataMaps.fireboxBurnTime(stack) > 0));
        addSlot(new FilteredSlot(container, 1, 62, 27, stack -> HbmDataMaps.fireboxBurnTime(stack) > 0));
        addPlayerInventorySlots(8, 86);
        addDataSlots(data);
    }

    public static FireboxMenu firebox(int containerId, Inventory playerInventory) {
        return firebox(containerId, playerInventory, new SimpleContainer(FireboxBlockEntity.SLOT_COUNT), new SimpleContainerData(FireboxBlockEntity.VALUES * 2));
    }

    public static FireboxMenu firebox(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        return new FireboxMenu(HbmMenuTypes.HEATER_FIREBOX.get(), containerId, playerInventory, container, data);
    }

    public static FireboxMenu oven(int containerId, Inventory playerInventory) {
        return oven(containerId, playerInventory, new SimpleContainer(FireboxBlockEntity.SLOT_COUNT), new SimpleContainerData(FireboxBlockEntity.VALUES * 2));
    }

    public static FireboxMenu oven(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        return new FireboxMenu(HbmMenuTypes.HEATER_OVEN.get(), containerId, playerInventory, container, data);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
