package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there to be drawn; the block state has everything. */
public final class SpinnyLightBlockEntity extends BlockEntity {
    public SpinnyLightBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.SPINNY_LIGHT.get(), pos, state);
    }
}
