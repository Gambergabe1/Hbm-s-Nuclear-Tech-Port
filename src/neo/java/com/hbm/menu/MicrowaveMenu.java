package com.hbm.menu;

import com.hbm.blockentity.furnace.MicrowaveBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.slot.BatteryInputSlot;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class MicrowaveMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_FASTER = 0;
    public static final int BUTTON_SLOWER = 1;

    public MicrowaveMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MicrowaveBlockEntity.SLOT_COUNT), new SimpleContainerData(MicrowaveBlockEntity.dataCount(0)));
    }

    public MicrowaveMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_MICROWAVE.get(), containerId, playerInventory, container, MicrowaveBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_MICROWAVE);
        addSlot(new BatteryInputSlot(container, MicrowaveBlockEntity.SLOT_BATTERY, 8, 53));
        addSlot(new FilteredSlot(container, MicrowaveBlockEntity.SLOT_INPUT, 80, 35, stack -> Smelting.canSmelt(playerInventory.player.level(), stack)));
        addSlot(new OutputSlot(container, MicrowaveBlockEntity.SLOT_OUTPUT, 140, 35));
        addPlayerInventorySlots(8, 86);
        addDataSlots(data);
    }

    public int getSpeed() {
        return getOption();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_FASTER && button != BUTTON_SLOWER) {
            return false;
        }
        if (container instanceof MicrowaveBlockEntity microwave) {
            microwave.changeSpeed(button == BUTTON_FASTER ? 1 : -1);
        }
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
