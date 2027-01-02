package com.hbm.menu;

import com.hbm.blockentity.MissileAssemblyBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class MissileAssemblyMenu extends AbstractMachineMenu {
    public static final int BUTTON_ASSEMBLE = 0;
    private static final int SLOT_Y = 36;

    public MissileAssemblyMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MissileAssemblyBlockEntity.SLOT_COUNT));
    }

    public MissileAssemblyMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.MACHINE_MISSILE_ASSEMBLY.get(), containerId, playerInventory, container, MissileAssemblyBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int i = 0; i < MissileAssemblyBlockEntity.SLOT_OUTPUT; i++) {
            int slot = i;
            addSlot(new FilteredSlot(container, slot, 8 + slot * 18, SLOT_Y, stack -> MissileAssemblyBlockEntity.fitsSlot(slot, stack)));
        }
        addSlot(new FilteredSlot(container, MissileAssemblyBlockEntity.SLOT_OUTPUT, 152, SLOT_Y, stack -> false));
        addPlayerInventorySlots(8, 140);
    }

    public Container getParts() {
        return container;
    }

    /** Whether there is everything that it takes. */
    public boolean isReady() {
        return container.getItem(MissileAssemblyBlockEntity.SLOT_OUTPUT).isEmpty() && MissileAssemblyBlockEntity.result(container).isPresent();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        return button == BUTTON_ASSEMBLE && container instanceof MissileAssemblyBlockEntity station && station.assemble();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, MissileAssemblyBlockEntity.SLOT_OUTPUT) || moveWithinPlayerInventory(stack, index);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
