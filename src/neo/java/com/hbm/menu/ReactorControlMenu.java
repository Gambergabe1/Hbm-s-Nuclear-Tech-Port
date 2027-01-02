package com.hbm.menu;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.blockentity.reactor.ReactorControlBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.reactor.SteamGrade;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class ReactorControlMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = AbstractReactorMenu.BUTTON_TOGGLE;
    public static final int BUTTON_COMPRESS = AbstractReactorMenu.BUTTON_COMPRESS;
    public static final int BUTTON_AUTO = 2;
    public static final int BUTTON_RODS = AbstractReactorMenu.BUTTON_RODS;

    private static final int CORE_HEAT = 0;
    private static final int HULL_HEAT = 1;
    private static final int RODS = 2;
    private static final int FUEL = 3;
    private static final int TANKS = 4;
    private static final int NUMBERS = TANKS + 2 * AbstractReactorBlockEntity.TANKS;

    private final LongData numbers;

    public ReactorControlMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(ReactorControlBlockEntity.SLOT_COUNT),
            new SimpleContainerData(ReactorControlBlockEntity.dataCount(0)), LongData.receiving(NUMBERS)
        );
    }

    public ReactorControlMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.MACHINE_CONTROLLER.get(), containerId, playerInventory, container, ReactorControlBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_CONTROLLER);
        this.numbers = numbers;
        addSlot(new FilteredSlot(container, ReactorControlBlockEntity.SLOT_SENSOR, 26, 53, stack -> stack.is(HbmItems.REACTOR_SENSOR)));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    private int number(int index) {
        return (int) numbers.getLong(index);
    }

    public int getCoreHeat() {
        return number(CORE_HEAT);
    }

    public int getHullHeat() {
        return number(HULL_HEAT);
    }

    public int getRods() {
        return number(RODS);
    }

    public int getFuelPercent() {
        return number(FUEL);
    }

    public int getAmount(int tank) {
        return number(TANKS + 2 * tank);
    }

    public int getCapacity(int tank) {
        return Math.max(1, number(TANKS + 2 * tank + 1));
    }

    public SteamGrade getGrade() {
        return SteamGrade.byId(getOption() % ReactorControlBlockEntity.FLAG_ON);
    }

    public boolean isOn() {
        return (getOption() & ReactorControlBlockEntity.FLAG_ON) != 0;
    }

    public boolean isAuto() {
        return (getOption() & ReactorControlBlockEntity.FLAG_AUTO) != 0;
    }

    public boolean isLinked() {
        return (getOption() & ReactorControlBlockEntity.FLAG_LINKED) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(getMenuContainer() instanceof ReactorControlBlockEntity control)) {
            return false;
        }
        if (button == BUTTON_AUTO) {
            control.toggleAuto();
            return true;
        }
        AbstractReactorBlockEntity reactor = control.reactor();
        if (reactor == null) {
            return false;
        }
        if (button == BUTTON_TOGGLE) {
            reactor.setOn(!reactor.isOn());
        } else if (button == BUTTON_COMPRESS) {
            reactor.compress();
        } else if (button >= BUTTON_RODS && button <= BUTTON_RODS + AbstractReactorBlockEntity.MAX_RODS) {
            reactor.setRods(button - BUTTON_RODS);
        } else {
            return false;
        }
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
