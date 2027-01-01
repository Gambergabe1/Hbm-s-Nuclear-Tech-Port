package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.GasFlareBlockEntity;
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

public final class GasFlareMenu extends AbstractPoweredMachineMenu {
    public GasFlareMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(GasFlareBlockEntity.SLOT_COUNT), new SimpleContainerData(GasFlareBlockEntity.dataCount(1)));
    }

    public GasFlareMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_FLARE.get(), containerId, playerInventory, container, GasFlareBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_FLARE);
        addSlot(new FilteredSlot(container, GasFlareBlockEntity.SLOT_BATTERY, 143, 71, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, GasFlareBlockEntity.SLOT_DRAIN, 17, 17));
        addSlot(new OutputSlot(container, GasFlareBlockEntity.SLOT_DRAINED, 17, 53));
        addSlot(new FilteredSlot(container, GasFlareBlockEntity.UPGRADE_START, 80, 71, GasFlareBlockEntity::isUpgrade));
        addSlot(new FilteredSlot(container, GasFlareBlockEntity.UPGRADE_START + 1, 98, 71, GasFlareBlockEntity::isUpgrade));
        addPlayerInventorySlots(8, 121);
        addDataSlots(data);
    }

    public boolean has(int option) {
        return (getOption() & option) != 0;
    }

    /** The buttons go by the option they switch. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != GasFlareBlockEntity.OPTION_OPEN && button != GasFlareBlockEntity.OPTION_IGNITED) {
            return false;
        }
        if (container instanceof GasFlareBlockEntity flare) {
            flare.toggle(button);
        }
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
