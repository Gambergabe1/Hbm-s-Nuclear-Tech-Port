package com.hbm.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/** Something happens to it when it is thrown away. */
public class DropReactionItem extends LoreItem {
    private final Consumer<ItemEntity> reaction;

    /** @param reaction called every tick while it lies around, on both sides */
    public DropReactionItem(Properties properties, Consumer<ItemEntity> reaction) {
        super(properties);
        this.reaction = reaction;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        reaction.accept(entity);
        return entity.isRemoved();
    }
}
