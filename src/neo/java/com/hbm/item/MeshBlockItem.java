package com.hbm.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** A block that looks like a mesh in the inventory, too. */
public final class MeshBlockItem extends BlockItem implements MeshItem {
    public MeshBlockItem(Block block, Properties properties) {
        super(block, properties);
    }
}
