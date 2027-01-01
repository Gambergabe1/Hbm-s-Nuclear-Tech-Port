package com.hbm.menu;

import com.hbm.blockentity.ElectricFurnaceBlockEntity;
import com.hbm.blockentity.RTGFurnaceBlockEntity;
import com.hbm.item.RTGPelletItem;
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

public final class RTGFurnaceMenu extends AbstractPoweredMachineMenu {
    public RTGFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(RTGFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(RTGFurnaceBlockEntity.dataCount(0)));
    }

    public RTGFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_RTG_FURNACE.get(), containerId, playerInventory, container, RTGFurnaceBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_RTG_FURNACE);
        addSlot(new FilteredSlot(container, RTGFurnaceBlockEntity.SLOT_INPUT, 56, 17, stack -> ElectricFurnaceBlockEntity.hasRecipe(playerInventory.player.level(), stack)));
        for (int pellet = 0; pellet < 3; pellet++) {
            addSlot(new FilteredSlot(container, RTGFurnaceBlockEntity.FIRST_PELLET_SLOT + pellet, 38 + pellet * 18, 53, stack -> stack.getItem() instanceof RTGPelletItem));
        }
        addSlot(new OutputSlot(container, RTGFurnaceBlockEntity.SLOT_OUTPUT, 116, 35));
        addPlayerInventorySlots(8, 84);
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
