package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there to be ticked. */
public final class CreatureAssemblerBlockEntity extends BlockEntity {
    public CreatureAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.CREATURE_ASSEMBLER.get(), pos, state);
    }
}
