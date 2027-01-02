package com.hbm.block;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.safe.SafeReactor;
import com.mojang.serialization.MapCodec;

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

/** The middle of the S.A.F.E. reactor. Its menu opens at the hatches. */
public final class SafeCoreBlock extends BaseEntityBlock {
    public static final MapCodec<SafeCoreBlock> CODEC = simpleCodec(SafeCoreBlock::new);

    public SafeCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SafeCoreBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SafeCoreBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof AbstractPoweredMachineBlockEntity machine) {
                if (tickLevel.isClientSide) {
                    machine.clientTick();
                } else {
                    machine.serverTick();
                }
            }
        };
    }

    /** Pipes at the hatches remember what they have found there. */
    private static void updateHatches(Level level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int height : SafeReactor.HATCH_HEIGHTS) {
                level.invalidateCapabilities(pos.relative(side, SafeReactor.HATCH_DISTANCE).above(height));
            }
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
