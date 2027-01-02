package com.hbm.menu;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.reactor.SteamGrade;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/** What both nuclear reactors show: heat, tanks and steam. */
public abstract class AbstractReactorMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = 0;
    public static final int BUTTON_COMPRESS = 1;
    /** Plus how far the control rods shall be out, in percent. */
    public static final int BUTTON_RODS = 100;

    private static final int CORE_HEAT = 0;
    private static final int HULL_HEAT = 1;
    private static final int RODS = 2;

    private final LongData numbers;

    protected AbstractReactorMenu(
        MenuType<?> type, int containerId, Inventory playerInventory, Container container, int slotCount, ContainerData data, LongData numbers, Supplier<? extends Block> block
    ) {
        super(type, containerId, playerInventory, container, slotCount, data, AbstractReactorBlockEntity.TANKS, block);
        this.numbers = numbers;
    }

    protected final void addReactorData() {
        addDataSlots(data);
        addDataSlots(numbers);
    }

    protected final int number(int index) {
        return (int) numbers.getLong(index);
    }

    public final int getCoreHeat() {
        return number(CORE_HEAT);
    }

    public final int getHullHeat() {
        return number(HULL_HEAT);
    }

    public final int getRods() {
        return number(RODS);
    }

    public final SteamGrade getGrade() {
        return SteamGrade.byId(getOption() % AbstractReactorBlockEntity.FLAG_ON);
    }

    public final boolean isOn() {
        return (getOption() & AbstractReactorBlockEntity.FLAG_ON) != 0;
    }

    public abstract int getCapacity(int tank);

    @Override
    public final boolean clickMenuButton(Player player, int button) {
        if (!(getMenuContainer() instanceof AbstractReactorBlockEntity reactor)) {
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
    protected final boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
