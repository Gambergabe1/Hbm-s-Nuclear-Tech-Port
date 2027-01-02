package com.hbm.menu;

import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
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
import net.neoforged.neoforge.capabilities.Capabilities;

public final class SafeReactorMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = 0;
    private static final int TANKS = 3;

    private final LongData numbers;

    public SafeReactorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SafeCoreBlockEntity.SLOT_COUNT), new SimpleContainerData(SafeCoreBlockEntity.dataCount(TANKS)), LongData.receiving(1));
    }

    public SafeReactorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.FWATZ.get(), containerId, playerInventory, container, SafeCoreBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.FWATZ_CORE);
        this.numbers = numbers;
        addSlot(new FilteredSlot(container, SafeCoreBlockEntity.SLOT_BATTERY, 130, 90, stack -> stack.getCapability(Capabilities.EnergyStorage.ITEM) != null));
        addSlot(new FilteredSlot(container, SafeCoreBlockEntity.SLOT_CORE, 80, 45, SafeCoreBlockEntity::isCore));
        addSlot(new FluidContainerSlot(container, SafeCoreBlockEntity.SLOT_ANTIMATTER_IN, 8, 90));
        addSlot(new FluidContainerSlot(container, SafeCoreBlockEntity.SLOT_ANTISCHRABIDIUM_IN, 152, 90));
        addSlot(new OutputSlot(container, SafeCoreBlockEntity.SLOT_ANTIMATTER_OUT, 8, 108));
        addSlot(new OutputSlot(container, SafeCoreBlockEntity.SLOT_ANTISCHRABIDIUM_OUT, 152, 108));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    public long getStoredPower() {
        return numbers.getLong(0);
    }

    public boolean isOn() {
        return (getOption() & SafeCoreBlockEntity.FLAG_ON) != 0;
    }

    /** Players stand at the hatches, far from the core. */
    @Override
    public boolean stillValid(Player player) {
        return getMenuContainer().stillValid(player);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_TOGGLE || !(getMenuContainer() instanceof SafeCoreBlockEntity core)) {
            return false;
        }
        core.toggle();
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
