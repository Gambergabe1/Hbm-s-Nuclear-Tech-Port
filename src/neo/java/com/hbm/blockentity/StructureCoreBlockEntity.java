package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Lets the client show what is missing around the core of an unfinished machine. */
public final class StructureCoreBlockEntity extends BlockEntity {
    public StructureCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.STRUCTURE_CORE.get(), pos, blockState);
    }
}
