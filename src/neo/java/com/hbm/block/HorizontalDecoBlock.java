package com.hbm.block;

import java.util.function.Function;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Non-full decoration block that faces the way the player looked when placing it. */
public class HorizontalDecoBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<HorizontalDecoBlock> CODEC = simpleCodec(HorizontalDecoBlock::new);

    private static final VoxelShape WALL_NORTH = box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape WALL_SOUTH = box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape WALL_WEST = box(14, 0, 0, 16, 16, 16);
    private static final VoxelShape WALL_EAST = box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape ROOF = box(0, 0, 0, 16, 1, 16);

    private static final VoxelShape BEAM = box(7, 0, 7, 9, 16, 9);
    private static final VoxelShape SCAFFOLD_X = box(2, 0, 0, 14, 16, 16);
    private static final VoxelShape SCAFFOLD_Z = box(0, 0, 2, 16, 16, 14);

    private final Function<Direction, VoxelShape> shape;

    public HorizontalDecoBlock(BlockBehaviour.Properties properties) {
        this(properties, direction -> Shapes.block());
    }

    public HorizontalDecoBlock(BlockBehaviour.Properties properties, Function<Direction, VoxelShape> shape) {
        super(properties);
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static VoxelShape wallShape(Direction facing) {
        return switch (facing) {
            case SOUTH -> WALL_SOUTH;
            case WEST -> WALL_WEST;
            case EAST -> WALL_EAST;
            default -> WALL_NORTH;
        };
    }

    public static VoxelShape beamShape(Direction facing) {
        return BEAM;
    }

    public static VoxelShape scaffoldShape(Direction facing) {
        return facing.getAxis() == Direction.Axis.X ? SCAFFOLD_X : SCAFFOLD_Z;
    }

    public static VoxelShape roofShape(Direction facing) {
        return ROOF;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.apply(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
