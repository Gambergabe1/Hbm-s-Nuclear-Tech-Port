package com.hbm.block.furnace;

import com.hbm.block.AbstractFacingMachineBlock;
import com.hbm.blockentity.furnace.MicrowaveBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** The block entity renderer draws it. */
public final class MicrowaveBlock extends AbstractFacingMachineBlock {
    public static final MapCodec<MicrowaveBlock> CODEC = simpleCodec(MicrowaveBlock::new);
    /** At the back of the block. */
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
        Direction.NORTH, Block.box(2.0D, 0.0D, 4.0D, 14.0D, 7.0D, 16.0D),
        Direction.SOUTH, Block.box(2.0D, 0.0D, 0.0D, 14.0D, 7.0D, 12.0D),
        Direction.WEST, Block.box(4.0D, 0.0D, 2.0D, 16.0D, 7.0D, 14.0D),
        Direction.EAST, Block.box(0.0D, 0.0D, 2.0D, 12.0D, 7.0D, 14.0D)
    );

    public MicrowaveBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MicrowaveBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MicrowaveBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
