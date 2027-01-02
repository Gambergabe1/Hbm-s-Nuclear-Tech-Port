package com.hbm.block;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The middle of a machine that is used through its hatches. */
public abstract class AbstractHatchedCoreBlock extends BaseEntityBlock {
    private final int hatchDistance;

    protected AbstractHatchedCoreBlock(Properties properties, int hatchDistance) {
        super(properties);
        this.hatchDistance = hatchDistance;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, serverState, blockEntity) -> {
            if (blockEntity instanceof AbstractPoweredMachineBlockEntity machine) {
                machine.serverTick();
            }
        };
    }

    /** Pipes and cables at the hatches remember what they have found there. */
    private void updateHatches(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            level.invalidateCapabilities(pos.relative(side, hatchDistance));
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        updateHatches(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
        updateHatches(level, pos);
    }
}
