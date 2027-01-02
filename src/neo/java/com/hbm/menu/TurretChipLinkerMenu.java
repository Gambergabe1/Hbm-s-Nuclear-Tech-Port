package com.hbm.menu;

import com.hbm.blockentity.TurretChipLinkerBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class TurretChipLinkerMenu extends AbstractMachineMenu {
    public TurretChipLinkerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(TurretChipLinkerBlockEntity.SLOT_COUNT));
    }

    public TurretChipLinkerMenu(int containerId, Inventory playerInventory, Container container) {
        super(HbmMenuTypes.MACHINE_TELELINKER.get(), containerId, playerInventory, container, TurretChipLinkerBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int slot = 0; slot < TurretChipLinkerBlockEntity.SLOT_COUNT; slot++) {
            addSlot(new FilteredSlot(container, slot, 44 + slot * 36, 35, TurretChipLinkerBlockEntity::isChip));
        }
        addPlayerInventorySlots(8, 84);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return TurretChipLinkerBlockEntity.isChip(stack) && moveToRange(stack, 0, TurretChipLinkerBlockEntity.SLOT_COUNT) || moveWithinPlayerInventory(stack, index);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
