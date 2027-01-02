package com.hbm.menu;

import com.hbm.blockentity.WasteDrumBlockEntity;
import com.hbm.menu.slot.SingleItemSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class WasteDrumMenu extends AbstractMachineMenu {
    public WasteDrumMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(WasteDrumBlockEntity.SLOT_COUNT));
    }

    public WasteDrumMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.MACHINE_WASTE_DRUM.get(), containerId, playerInventory, container, WasteDrumBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        int slot = 0;
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                // A square without its corners.
                if (row % 3 != 0 || column % 3 != 0) {
                    addSlot(new SingleItemSlot(
                        container, slot++, 53 + 18 * column, 21 + 18 * row,
                        stack -> WasteDrumBlockEntity.accepts(playerInventory.player.level(), stack)
                    ));
                }
            }
        }
        addPlayerInventorySlots(8, 112);
    }

    @Override
    public boolean stillValid(Player player) {
        return isMachineStillValid(player, HbmBlocks.MACHINE_WASTE_DRUM.get());
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return slots.getFirst().mayPlace(stack) ? moveToRange(stack, 0, WasteDrumBlockEntity.SLOT_COUNT) : moveWithinPlayerInventory(stack, index);
    }
}
