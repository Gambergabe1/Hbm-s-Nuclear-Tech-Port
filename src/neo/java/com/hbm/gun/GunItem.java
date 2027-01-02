package com.hbm.gun;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** What it fires and how comes from the {@link com.hbm.registry.HbmDataMaps#GUNS} data map; {@link GunHandler} does the work. */
public class GunItem extends Item {
    public GunItem(Properties properties) {
        super(properties.stacksTo(1).setNoRepair());
    }

    /** Otherwise the gun would dip with every shot. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }
}
