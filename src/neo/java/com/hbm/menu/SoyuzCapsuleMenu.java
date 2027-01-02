package com.hbm.menu;

import com.hbm.blockentity.SoyuzCapsuleBlockEntity;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SoyuzCapsuleMenu extends AbstractMachineMenu {
    public SoyuzCapsuleMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SoyuzCapsuleBlockEntity.SLOT_COUNT));
    }

    public SoyuzCapsuleMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.SOYUZ_CAPSULE.get(), containerId, playerInventory, container, SoyuzCapsuleBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int slot = 0; slot < SoyuzCapsuleBlockEntity.SLOT_ROCKET; slot++) {
            addSlot(new Slot(container, slot, 44 + slot % 6 * 18, 17 + slot / 6 * 18));
        }
        addSlot(new Slot(container, SoyuzCapsuleBlockEntity.SLOT_ROCKET, 8, 35));
        addPlayerInventorySlots(8, 86);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, SoyuzCapsuleBlockEntity.SLOT_ROCKET);
    }
}
