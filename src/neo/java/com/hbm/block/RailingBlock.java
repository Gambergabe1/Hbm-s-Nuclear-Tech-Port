package com.hbm.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A handrail along one side of the block, or along two for a corner. Too high to jump over. */
public final class RailingBlock extends HorizontalDirectionalBlock {
    private static final double HEIGHT = 16.0D;
    private static final double COLLISION_HEIGHT = 24.0D;

    private final boolean corner;

    public RailingBlock(boolean corner, Properties properties) {
        super(properties);
        this.corner = corner;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<RailingBlock> codec() {
        return simpleCodec(properties -> new RailingBlock(corner, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state.getValue(FACING), HEIGHT);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state.getValue(FACING), COLLISION_HEIGHT);
    }

    private VoxelShape shape(Direction facing, double height) {
        VoxelShape shape = side(facing, height);
        return corner ? Shapes.or(shape, side(facing.getClockWise(), height)) : shape;
    }

    /** The rail is on the side opposite to where it faces. */
    private static VoxelShape side(Direction facing, double height) {
        return switch (facing) {
            case SOUTH -> box(0.0D, 0.0D, 0.0D, 16.0D, height, 2.0D);
            case EAST -> box(0.0D, 0.0D, 0.0D, 2.0D, height, 16.0D);
            case WEST -> box(14.0D, 0.0D, 0.0D, 16.0D, height, 16.0D);
            default -> box(0.0D, 0.0D, 14.0D, 16.0D, height, 16.0D);
        };
    }
}
