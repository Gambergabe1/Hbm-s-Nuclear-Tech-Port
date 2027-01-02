package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.FreeElectronLaserBlockEntity;
import com.hbm.item.LaserCrystalItem;
import com.hbm.machine.Wavelength;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class FreeElectronLaserMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = 0;

    public FreeElectronLaserMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(FreeElectronLaserBlockEntity.SLOT_COUNT), new SimpleContainerData(FreeElectronLaserBlockEntity.dataCount(0)));
    }

    public FreeElectronLaserMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_FEL.get(), containerId, playerInventory, container, FreeElectronLaserBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_FEL);
        addSlot(new FilteredSlot(container, FreeElectronLaserBlockEntity.SLOT_BATTERY, 182, 144, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, FreeElectronLaserBlockEntity.SLOT_CRYSTAL, 141, 23, stack -> LaserCrystalItem.wavelengthOf(stack) != Wavelength.NONE));
        addPlayerInventorySlots(8, 83);
        addDataSlots(data);
    }

    public boolean isOn() {
        return (getOption() & FreeElectronLaserBlockEntity.OPTION_ON) != 0;
    }

    /** Whether the beam goes through a SILEX. */
    public boolean hasTarget() {
        return (getOption() & FreeElectronLaserBlockEntity.OPTION_TARGET) != 0;
    }

    /** What comes out of the laser right now. */
    public Wavelength getBeam() {
        return getDataValue(4) == 0 ? Wavelength.NONE : LaserCrystalItem.wavelengthOf(slots.get(FreeElectronLaserBlockEntity.SLOT_CRYSTAL).getItem());
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_TOGGLE && getMenuContainer() instanceof FreeElectronLaserBlockEntity laser) {
            laser.toggle();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
