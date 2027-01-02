package com.hbm.menu.slot;

import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Takes a single item of a certain kind. */
public final class PartSlot extends FilteredSlot {
    public PartSlot(Container container, int slot, int x, int y, Predicate<ItemStack> filter) {
        super(container, slot, x, y, filter);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
