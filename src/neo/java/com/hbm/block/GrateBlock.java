package com.hbm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Thin floor plate that sits at one of eight heights, depending on where it was placed. */
public final class GrateBlock extends Block {
    public static final IntegerProperty HEIGHT = IntegerProperty.create("height", 0, 7);
    private static final VoxelShape[] SHAPES = new VoxelShape[8];

    static {
        for (int height = 0; height < SHAPES.length; height++) {
            SHAPES[height] = box(0, height * 2, 0, 16, height * 2 + 2, 16);
        }
    }

    public GrateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HEIGHT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isVertical()) {
            return defaultBlockState().setValue(HEIGHT, face == Direction.UP ? 0 : 7);
        }
        double hit = context.getClickLocation().y - context.getClickedPos().getY();
        return defaultBlockState().setValue(HEIGHT, Mth.clamp(Mth.floor(hit * 8.0D), 0, 7));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(HEIGHT)];
    }
}
