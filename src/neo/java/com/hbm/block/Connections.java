package com.hbm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.BlockCapability;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** What cables and pipes with an arm for each connected side have in common. */
final class Connections {
    private static final Direction[] SIDES = Direction.values();

    private final BlockCapability<?, @Nullable Direction> capability;
    private final VoxelShape[] shapes = new VoxelShape[1 << SIDES.length];

    /**
     * @param capability what a neighbor needs to be connected to
     * @param radius     of the arms, in pixels
     */
    Connections(BlockCapability<?, @Nullable Direction> capability, double radius) {
        this.capability = capability;
        double min = 8.0D - radius;
        double max = 8.0D + radius;
        for (int sides = 0; sides < shapes.length; sides++) {
            VoxelShape shape = Block.box(min, min, min, max, max, max);
            for (Direction side : SIDES) {
                if ((sides & bit(side)) != 0) {
                    shape = Shapes.or(shape, Block.box(
                        side == Direction.WEST ? 0.0D : min, side == Direction.DOWN ? 0.0D : min, side == Direction.NORTH ? 0.0D : min,
                        side == Direction.EAST ? 16.0D : max, side == Direction.UP ? 16.0D : max, side == Direction.SOUTH ? 16.0D : max
                    ));
                }
            }
            shapes[sides] = shape;
        }
    }

    private static int bit(Direction side) {
        return 1 << side.get3DDataValue();
    }

    static void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction side : SIDES) {
            builder.add(PipeBlock.PROPERTY_BY_DIRECTION.get(side));
        }
    }

    static BlockState disconnected(BlockState state) {
        for (Direction side : SIDES) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false);
        }
        return state;
    }

    BlockState connect(BlockState state, Level level, BlockPos pos) {
        for (Direction side : SIDES) {
            BlockPos neighbor = pos.relative(side);
            if (level.isLoaded(neighbor)) {
                state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), level.getCapability(capability, neighbor, side.getOpposite()) != null);
            }
        }
        return state;
    }

    /** Looks again a tick later, when a large machine next to it is complete. */
    static void scheduleUpdate(LevelAccessor level, BlockPos pos, Block block) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, block, 1);
        }
    }

    void update(BlockState state, ServerLevel level, BlockPos pos) {
        BlockState connected = connect(state, level, pos);
        if (connected != state) {
            level.setBlock(pos, connected, Block.UPDATE_CLIENTS);
        }
    }

    VoxelShape shape(BlockState state) {
        int sides = 0;
        for (Map.Entry<Direction, BooleanProperty> side : PipeBlock.PROPERTY_BY_DIRECTION.entrySet()) {
            if (state.getValue(side.getValue())) {
                sides |= bit(side.getKey());
            }
        }
        return shapes[sides];
    }
}
