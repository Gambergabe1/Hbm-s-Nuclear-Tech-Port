package com.hbm.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/** Holds one item at a time, even of those that stack. */
public class SingleItemSlot extends FilteredSlot {
    public SingleItemSlot(Container container, int slot, int x, int y, Predicate<ItemStack> filter) {
        super(container, slot, x, y, filter);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
