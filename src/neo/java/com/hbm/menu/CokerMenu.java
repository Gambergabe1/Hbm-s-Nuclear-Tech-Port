package com.hbm.menu;

import com.hbm.blockentity.CokerBlockEntity;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class CokerMenu extends AbstractPoweredMachineMenu {
    private static final int TANKS = 2;

    public CokerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CokerBlockEntity.SLOT_COUNT), new SimpleContainerData(CokerBlockEntity.dataCount(TANKS)));
    }

    public CokerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_COKER.get(), containerId, playerInventory, container, CokerBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.MACHINE_COKER);
        addSlot(new OutputSlot(container, CokerBlockEntity.SLOT_OUTPUT, 97, 27));
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    /** The heat that went into the current run. */
    public int getProgress() {
        return getDataValue(2);
    }

    public int getHeat() {
        return getOption() * CokerBlockEntity.HEAT_STEP;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
