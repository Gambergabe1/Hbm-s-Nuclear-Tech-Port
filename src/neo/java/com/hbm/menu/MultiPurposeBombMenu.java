package com.hbm.menu;

import com.hbm.blockentity.MultiPurposeBombBlockEntity;
import com.hbm.bomb.BombFiller;
import com.hbm.menu.slot.PartSlot;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class MultiPurposeBombMenu extends AbstractMachineMenu {
    public MultiPurposeBombMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MultiPurposeBombBlockEntity.SLOT_COUNT));
    }

    public MultiPurposeBombMenu(int containerId, Inventory inventory, Container container) {
        super(HbmMenuTypes.BOMB_MULTI.get(), containerId, inventory, container, MultiPurposeBombBlockEntity.SLOT_COUNT, new SimpleContainerData(0), 0);
        for (int i = 0; i < MultiPurposeBombBlockEntity.SLOT_COUNT; i++) {
            int slot = i;
            addSlot(new PartSlot(container, slot, 44 + slot % 3 * 18, 26 + slot / 3 * 18, stack -> MultiPurposeBombBlockEntity.accepts(slot, stack)));
        }
        addPlayerInventorySlots(8, 84);
    }

    public BombFiller firstFiller() {
        return HbmDataMaps.bombFiller(container.getItem(MultiPurposeBombBlockEntity.SLOT_FIRST_FILLER));
    }

    public BombFiller secondFiller() {
        return HbmDataMaps.bombFiller(container.getItem(MultiPurposeBombBlockEntity.SLOT_SECOND_FILLER));
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, MultiPurposeBombBlockEntity.SLOT_COUNT) || moveWithinPlayerInventory(stack, index);
    }
}
