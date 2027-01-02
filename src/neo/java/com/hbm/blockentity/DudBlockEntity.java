package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there so that the bomb can stick out of the ground at any angle. */
public final class DudBlockEntity extends BlockEntity {
    public DudBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.DUD.get(), pos, state);
    }
}
