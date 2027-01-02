package com.hbm.block;

import com.hbm.bomb.Detonatable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** A bomb with parts inside. It goes off as soon as it gets a redstone signal or a detonator tells it to. */
public abstract class AbstractBombBlock extends AbstractStorageBlock implements Detonatable {
    protected AbstractBombBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (level instanceof ServerLevel serverLevel && level.hasNeighborSignal(pos)) {
            detonate(serverLevel, pos);
        }
    }
}
