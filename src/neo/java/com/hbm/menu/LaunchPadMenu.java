package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.LaunchPadBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.missile.Missile;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class LaunchPadMenu extends AbstractPoweredMachineMenu {
    public LaunchPadMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(LaunchPadBlockEntity.SLOT_COUNT), new SimpleContainerData(LaunchPadBlockEntity.dataCount(0)));
    }

    public LaunchPadMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.LAUNCH_PAD.get(), containerId, playerInventory, container, LaunchPadBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.LAUNCH_PAD);
        addSlot(new FilteredSlot(container, LaunchPadBlockEntity.SLOT_BATTERY, 134, 17, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, LaunchPadBlockEntity.SLOT_MISSILE, 26, 17, stack -> Missile.of(stack) != null));
        addSlot(new FilteredSlot(container, LaunchPadBlockEntity.SLOT_TARGET, 80, 17, LaunchPadBlockEntity::isDesignator));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
