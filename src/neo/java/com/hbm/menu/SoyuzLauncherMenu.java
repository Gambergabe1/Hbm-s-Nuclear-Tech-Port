package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.LaunchPadBlockEntity;
import com.hbm.blockentity.SoyuzLauncherBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.SoyuzSkin;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SoyuzLauncherMenu extends AbstractPoweredMachineMenu {
    public static final int TANK_FUEL = 0;
    public static final int TANK_OXIDIZER = 1;
    public static final int BUTTON_SATELLITE = 0;
    public static final int BUTTON_CARGO = 1;
    public static final int BUTTON_LAUNCH = 2;
    private static final int TANKS = 2;

    public SoyuzLauncherMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SoyuzLauncherBlockEntity.SLOT_COUNT), new SimpleContainerData(SoyuzLauncherBlockEntity.dataCount(TANKS)));
    }

    public SoyuzLauncherMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.SOYUZ_LAUNCHER.get(), containerId, playerInventory, container, SoyuzLauncherBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.SOYUZ_LAUNCHER);
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_BATTERY, 44, 108, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_ROCKET, 62, 18, stack -> SoyuzSkin.of(stack) != null));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_TARGET, 62, 36, LaunchPadBlockEntity::isDesignator));
        // Players can send anything into space.
        addSlot(new Slot(container, SoyuzLauncherBlockEntity.SLOT_SATELLITE, 116, 18));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_MODULE, 116, 36, SoyuzLauncherBlockEntity::isModule));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_FUEL, 8, 90, SoyuzLauncherBlockEntity::isFuel));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_FUEL_OUTPUT, 8, 108, stack -> false));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_OXIDIZER, 26, 90, SoyuzLauncherBlockEntity::isOxidizer));
        addSlot(new FilteredSlot(container, SoyuzLauncherBlockEntity.SLOT_OXIDIZER_OUTPUT, 26, 108, stack -> false));
        for (int slot = 0; slot < SoyuzLauncherBlockEntity.SLOT_COUNT - SoyuzLauncherBlockEntity.SLOT_CARGO; slot++) {
            addSlot(new Slot(container, SoyuzLauncherBlockEntity.SLOT_CARGO + slot, 62 + slot % 6 * 18, 72 + slot / 6 * 18));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public boolean isCargoMode() {
        return SoyuzLauncherBlockEntity.isCargoMode(getOption());
    }

    public boolean hasRocket() {
        return SoyuzLauncherBlockEntity.hasRocket(container);
    }

    public boolean hasFuel() {
        return SoyuzLauncherBlockEntity.hasFuel(getOption());
    }

    public boolean hasOxidizer() {
        return SoyuzLauncherBlockEntity.hasOxidizer(getOption());
    }

    public SoyuzLauncherBlockEntity.Requirement getTarget() {
        return SoyuzLauncherBlockEntity.target(container, isCargoMode());
    }

    public SoyuzLauncherBlockEntity.Requirement getSatellite() {
        return SoyuzLauncherBlockEntity.satellite(container, isCargoMode());
    }

    public SoyuzLauncherBlockEntity.Requirement getModule() {
        return SoyuzLauncherBlockEntity.module(container, isCargoMode());
    }

    /** In ticks. */
    public int getCountdown() {
        return getDataValue(2);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(container instanceof SoyuzLauncherBlockEntity launcher)) {
            return super.clickMenuButton(player, button);
        }
        switch (button) {
            case BUTTON_SATELLITE -> launcher.setCargoMode(false);
            case BUTTON_CARGO -> launcher.setCargoMode(true);
            case BUTTON_LAUNCH -> launcher.start();
            default -> {
                return false;
            }
        }
        return true;
    }

    /** The first slots that take it; anything else goes into the hold. */
    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return !isCargoMode() && Satellite.of(stack) != null && moveToSingleSlot(stack, SoyuzLauncherBlockEntity.SLOT_SATELLITE)
            || moveToSpecialSlot(stack)
            || moveToRange(stack, SoyuzLauncherBlockEntity.SLOT_CARGO, SoyuzLauncherBlockEntity.SLOT_COUNT);
    }

    private boolean moveToSpecialSlot(ItemStack stack) {
        boolean moved = false;
        for (int slot = 0; slot < SoyuzLauncherBlockEntity.SLOT_CARGO && !stack.isEmpty(); slot++) {
            moved |= slot != SoyuzLauncherBlockEntity.SLOT_SATELLITE && slots.get(slot).mayPlace(stack) && moveToSingleSlot(stack, slot);
        }
        return moved;
    }
}
