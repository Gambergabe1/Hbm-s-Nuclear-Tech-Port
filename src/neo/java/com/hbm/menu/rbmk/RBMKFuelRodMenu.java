package com.hbm.menu.rbmk;

import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.menu.AbstractMachineMenu;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class RBMKFuelRodMenu extends AbstractMachineMenu {
    public RBMKFuelRodMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(1));
    }

    public RBMKFuelRodMenu(int containerId, Inventory inventory, Container container) {
        super(HbmMenuTypes.RBMK_ROD.get(), containerId, inventory, container, 1, new SimpleContainerData(0), 0);
        addSlot(new Slot(container, 0, 80, 45) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof RBMKFuelRodItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addPlayerInventorySlots(8, 104);
    }

    public ItemStack getRod() {
        return slots.get(0).getItem();
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return stack.getItem() instanceof RBMKFuelRodItem ? moveToSingleSlot(stack, 0) : moveWithinPlayerInventory(stack, index);
    }
}
