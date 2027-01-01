package com.hbm.menu.heater;

import com.hbm.blockentity.heater.RadioThermalHeaterBlockEntity;
import com.hbm.item.RTGPelletItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public final class RadioThermalHeaterMenu extends AbstractHeaterMenu {
    private static final int COLUMNS = 5;

    public RadioThermalHeaterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RadioThermalHeaterBlockEntity.SLOT_COUNT), new SimpleContainerData(RadioThermalHeaterBlockEntity.FIRST_OWN_VALUE * 2));
    }

    public RadioThermalHeaterMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.HEATER_RT.get(), containerId, playerInventory, container, RadioThermalHeaterBlockEntity.SLOT_COUNT, data, RadioThermalHeaterBlockEntity.FIRST_OWN_VALUE, HbmBlocks.HEATER_RT);
        for (int slot = 0; slot < RadioThermalHeaterBlockEntity.SLOT_COUNT; slot++) {
            addSlot(new FilteredSlot(container, slot, 26 + slot % COLUMNS * 18, 22 + slot / COLUMNS * 18, stack -> stack.getItem() instanceof RTGPelletItem));
        }
        addPlayerInventorySlots(8, 94);
        addDataSlots(data);
    }
}
