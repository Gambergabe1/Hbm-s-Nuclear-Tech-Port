package com.hbm.menu;

import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.machine.LargeTankKind;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class FluidTankMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_MODE = 0;

    private final LargeTankKind kind;

    public FluidTankMenu(LargeTankKind kind, int containerId, Inventory playerInventory) {
        this(kind, containerId, playerInventory, new SimpleContainer(FluidTankBlockEntity.SLOT_COUNT), new SimpleContainerData(FluidTankBlockEntity.dataCount(1)));
    }

    public FluidTankMenu(LargeTankKind kind, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(kind.menuType(), containerId, playerInventory, container, FluidTankBlockEntity.SLOT_COUNT, data, 1, kind.block());
        this.kind = kind;
        addSlot(new FluidContainerSlot(container, FluidTankBlockEntity.SLOT_DRAIN, 35, 17));
        addSlot(new OutputSlot(container, FluidTankBlockEntity.SLOT_DRAINED, 35, 53));
        addSlot(new FluidContainerSlot(container, FluidTankBlockEntity.SLOT_FILL, 125, 17));
        addSlot(new OutputSlot(container, FluidTankBlockEntity.SLOT_FILLED, 125, 53));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public int getCapacity() {
        return kind.capacity();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_MODE) {
            return false;
        }
        if (container instanceof FluidTankBlockEntity tank) {
            tank.cycleMode();
        }
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
