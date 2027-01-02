package com.hbm.item;

import net.minecraft.world.item.ItemStack;

/** Ages all the time, which must not look as if it was another item. */
public final class UnstableItem extends LoreItem {
    public UnstableItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
