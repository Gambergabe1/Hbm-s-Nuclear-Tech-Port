package com.hbm.menu;

import com.hbm.blockentity.WatzBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.watz.WatzFuel;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class WatzMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_LOCK = 0;
    private static final int GRID = 6;

    private final ContainerData extraData;

    public WatzMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(WatzBlockEntity.SLOT_COUNT) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            },
            new SimpleContainerData(WatzBlockEntity.dataCount(WatzBlockEntity.TANKS)), new SimpleContainerData(WatzBlockEntity.EXTRA_DATA_COUNT)
        );
    }

    public WatzMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, ContainerData extraData) {
        super(HbmMenuTypes.WATZ.get(), containerId, playerInventory, container, WatzBlockEntity.SLOT_COUNT, data, WatzBlockEntity.TANKS, HbmBlocks.WATZ);
        this.extraData = extraData;
        int slot = 0;
        for (int row = 0; row < GRID; row++) {
            for (int column = 0; column < GRID; column++) {
                int fromCorner = Math.min(row, GRID - 1 - row) + Math.min(column, GRID - 1 - column);
                if (fromCorner > 1) {
                    int index = slot++;
                    addSlot(new FilteredSlot(
                        container, index, 17 + column * 18, 8 + row * 18, stack -> WatzFuel.of(stack) != null && container.canPlaceItem(index, stack)
                    ));
                }
            }
        }
        addPlayerInventorySlots(8, 147);
        addDataSlots(data);
        addDataSlots(extraData);
    }

    public int getHeat() {
        return extraData.get(0) & 0xFFFF | extraData.get(1) << 16;
    }

    public double getFlux() {
        return (extraData.get(2) & 0xFFFF | extraData.get(3) << 16) / 10.0D;
    }

    public int getCapacity() {
        return WatzBlockEntity.TANK_CAPACITY * Math.max(1, extraData.get(4));
    }

    public boolean isOn() {
        return (getOption() & WatzBlockEntity.FLAG_ON) != 0;
    }

    public boolean isLocked() {
        return (getOption() & WatzBlockEntity.FLAG_LOCKED) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_LOCK && getMenuContainer() instanceof WatzBlockEntity reactor) {
            reactor.toggleLock();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
