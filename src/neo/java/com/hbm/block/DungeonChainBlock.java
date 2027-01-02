package com.hbm.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

/** Hangs from the ceiling or along a wall, and can be climbed. */
public final class DungeonChainBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DungeonChainBlock> CODEC = simpleCodec(DungeonChainBlock::new);
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    public static final BooleanProperty END = BooleanProperty.create("end");

    public DungeonChainBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WALL, false).setValue(END, false));
    }

    @Override
    protected MapCodec<DungeonChainBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WALL, END);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockState hanging = defaultBlockState();
        if (face.getAxis().isHorizontal()) {
            BlockState onWall = hanging.setValue(WALL, true).setValue(FACING, face);
            if (hasWall(onWall, level, pos)) {
                return withEnd(onWall, level, pos);
            }
        }
        BlockState above = level.getBlockState(pos.above());
        if (above.is(this)) {
            return withEnd(above, level, pos);
        }
        if (canSurvive(hanging, level, pos)) {
            return withEnd(hanging, level, pos);
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState onWall = hanging.setValue(WALL, true).setValue(FACING, side);
            if (hasWall(onWall, level, pos)) {
                return withEnd(onWall, level, pos);
            }
        }
        return null;
    }

    private static boolean hasWall(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    private BlockState withEnd(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        boolean continues = below.is(this) && below.getValue(WALL) == state.getValue(WALL) || below.isFaceSturdy(level, pos.below(), Direction.UP);
        return state.setValue(END, !continues);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        if (above.is(this) && above.getValue(WALL) == state.getValue(WALL)) {
            return true;
        }
        return state.getValue(WALL) ? hasWall(state, level, pos) : above.isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? withEnd(state, level, pos) : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        double bottom = state.getValue(END) ? 4.0D : 0.0D;
        if (!state.getValue(WALL)) {
            return box(6.0D, bottom, 6.0D, 10.0D, 16.0D, 10.0D);
        }
        return switch (state.getValue(FACING)) {
            case SOUTH -> box(6.0D, bottom, 0.0D, 10.0D, 16.0D, 2.0D);
            case WEST -> box(14.0D, bottom, 6.0D, 16.0D, 16.0D, 10.0D);
            case EAST -> box(0.0D, bottom, 6.0D, 2.0D, 16.0D, 10.0D);
            default -> box(6.0D, bottom, 14.0D, 10.0D, 16.0D, 16.0D);
        };
    }
}
