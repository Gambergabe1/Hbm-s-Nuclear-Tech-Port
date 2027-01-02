package com.hbm.block;

import com.hbm.blockentity.CustomLauncherBlockEntity;
import com.hbm.bomb.Detonatable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fuels a custom missile and fires it as soon as any part of it gets a redstone signal or a detonator tells it to. */
public abstract class CustomLauncherBlock extends AbstractFrontMachineBlock implements Detonatable {
    protected CustomLauncherBlock(Properties properties) {
        super(properties);
    }

    /** How much of each fuel it holds, in millibuckets. */
    public abstract int capacity();

    /** Whether it can be set up for missiles of any size; otherwise it only takes the smallest ones. */
    public abstract boolean isAdjustable();

    @Override
    protected final BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CustomLauncherBlockEntity(pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (level instanceof ServerLevel serverLevel && level.hasNeighborSignal(pos)) {
            detonate(serverLevel, pos);
        }
    }

    @Override
    public final boolean detonate(ServerLevel level, BlockPos pos) {
        return machineAt(level, level.getBlockState(pos), pos) instanceof CustomLauncherBlockEntity launcher && launcher.launch(level);
    }
}
