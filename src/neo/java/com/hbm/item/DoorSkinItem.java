package com.hbm.item;

import com.hbm.block.door.LargeDoorBlock;
import com.hbm.blockentity.LargeDoorBlockEntity;
import com.hbm.door.LargeDoor;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Changes the look of a sliding blast door. It is not used up. */
public final class DoorSkinItem extends Item {
    private final int skin;

    public DoorSkinItem(Properties properties, int skin) {
        super(properties);
        this.skin = skin;
    }

    /** Comes before the door, which would open. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockState state = level.getBlockState(context.getClickedPos());
        if (!(state.getBlock() instanceof LargeDoorBlock block) || block.door() != LargeDoor.SLIDING_BLAST_DOOR) {
            return InteractionResult.PASS;
        }
        LargeDoorBlockEntity door = block.doorAt(level, state, context.getClickedPos());
        if (door == null || door.skin() == skin) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            door.setSkin(skin);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
