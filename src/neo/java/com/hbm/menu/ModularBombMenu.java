package com.hbm.menu;

import com.hbm.blockentity.ModularBombBlockEntity;
import com.hbm.bomb.ModularWarhead;
import com.hbm.menu.slot.PartSlot;
import com.hbm.registry.HbmMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class ModularBombMenu extends AbstractMachineMenu {
    private static final int COLUMNS = 9;

    public ModularBombMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ModularBombBlockEntity.SLOT_COUNT));
    }

    public ModularBombMenu(int containerId, Inventory inventory, Container container) {
        super(HbmMenuTypes.NUKE_CUSTOM.get(), containerId, inventory, container, ModularBombBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int slot = 0; slot < ModularBombBlockEntity.SLOT_COUNT; slot++) {
            addSlot(new PartSlot(container, slot, 8 + slot % COLUMNS * 18, 18 + slot / COLUMNS * 18, ModularWarhead::accepts));
        }
        addPlayerInventorySlots(8, 140);
    }

    /** What is in the slots right now. */
    public ModularWarhead warhead() {
        return ModularWarhead.of(container);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, ModularBombBlockEntity.SLOT_COUNT) || moveWithinPlayerInventory(stack, index);
    }
}
