package com.hbm.blockentity.rbmk;

import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Structural, moderator, reflector and absorber columns: they only conduct heat and interact with passing flux. */
public class RBMKPassiveBlockEntity extends AbstractRBMKBlockEntity {
    public RBMKPassiveBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_COLUMN_BE.get(), pos, state);
    }

    @Override
    protected void onMelt(ServerLevel level, int reduce) {
        boolean graphite = columnType() == RBMKColumnType.MODERATOR;
        int count = graphite ? 2 + level.random.nextInt(2) : 1 + level.random.nextInt(2);
        launchDebris(level, graphite ? HbmItems.DEBRIS_GRAPHITE : HbmItems.DEBRIS_METAL, count);
        super.onMelt(level, reduce);
    }
}
