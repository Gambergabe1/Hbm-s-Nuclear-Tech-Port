package com.hbm.menu;

import com.hbm.blockentity.collider.ColliderCoreBlockEntity;
import com.hbm.collider.ColliderState;
import com.hbm.menu.slot.BatteryInputSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ColliderMenu extends AbstractPoweredMachineMenu {
    private final LongData numbers;

    public ColliderMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(ColliderCoreBlockEntity.SLOT_COUNT), new SimpleContainerData(ColliderCoreBlockEntity.dataCount(0)), LongData.receiving(4));
    }

    public ColliderMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.HADRON.get(), containerId, playerInventory, container, ColliderCoreBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.HADRON_CORE);
        this.numbers = numbers;
        addSlot(new BatteryInputSlot(container, ColliderCoreBlockEntity.SLOT_BATTERY, 44, 108));
        addSlot(new Slot(container, ColliderCoreBlockEntity.SLOT_FIRST_INPUT, 17, 36));
        addSlot(new Slot(container, ColliderCoreBlockEntity.SLOT_SECOND_INPUT, 35, 36));
        addSlot(new OutputSlot(container, ColliderCoreBlockEntity.SLOT_FIRST_OUTPUT, 125, 36));
        addSlot(new OutputSlot(container, ColliderCoreBlockEntity.SLOT_SECOND_OUTPUT, 143, 36));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    public boolean is(int flag) {
        return (getOption() & flag) != 0;
    }

    public ColliderState getState() {
        return ColliderState.byId((int) numbers.getLong(0));
    }

    public ColliderState getLastState() {
        return ColliderState.byId((int) numbers.getLong(1));
    }

    public long getLastMomentum() {
        return numbers.getLong(2);
    }

    public BlockPos getLastPos() {
        return BlockPos.of(numbers.getLong(3));
    }

    /** Each setting is its own button. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        boolean known = button == ColliderCoreBlockEntity.FLAG_ON || button == ColliderCoreBlockEntity.FLAG_LINEAR || button == ColliderCoreBlockEntity.FLAG_HOPPER;
        if (!known || !(getMenuContainer() instanceof ColliderCoreBlockEntity core)) {
            return false;
        }
        core.toggle(button);
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToBatterySlot(stack)
            || moveToRange(stack, ColliderCoreBlockEntity.SLOT_FIRST_INPUT, ColliderCoreBlockEntity.SLOT_SECOND_INPUT + 1)
            || moveWithinPlayerInventory(stack, index);
    }
}
