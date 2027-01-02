package com.hbm.block.door;

import com.hbm.bomb.Detonatable;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.stream.Stream;

/** Sits in the middle of one side of a flat square of frames and fills it with hatches, or takes them away again. */
public final class SealControllerBlock extends HorizontalDirectionalBlock implements Detonatable {
    public static final MapCodec<SealControllerBlock> CODEC = simpleCodec(SealControllerBlock::new);
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Half the length of the largest frame. */
    private static final int MAX_SIZE = 6;

    public SealControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<SealControllerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
            .setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            toggle(level, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (level.isClientSide || powered == state.getValue(POWERED)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_CLIENTS);
        if (powered) {
            toggle(level, pos, state);
        }
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        return toggle(level, pos, level.getBlockState(pos));
    }

    /** @return false if it is not part of a frame */
    private static boolean toggle(Level level, BlockPos pos, BlockState state) {
        Direction inwards = state.getValue(FACING).getOpposite();
        for (int size = 1; size <= MAX_SIZE; size++) {
            BlockPos center = pos.relative(inwards, size);
            if (isFrame(level, center, size)) {
                boolean closed = square(center, size - 1).anyMatch(inside -> level.getBlockState(inside).is(HbmBlocks.SEAL_HATCH));
                fill(level, center, size - 1, !closed);
                return true;
            }
        }
        return false;
    }

    private static boolean isFrame(Level level, BlockPos center, int size) {
        return square(center, size)
            .filter(pos -> Math.max(Math.abs(pos.getX() - center.getX()), Math.abs(pos.getZ() - center.getZ())) == size)
            .map(level::getBlockState)
            .allMatch(state -> state.is(HbmBlocks.SEAL_FRAME) || state.is(HbmBlocks.SEAL_CONTROLLER));
    }

    private static void fill(Level level, BlockPos center, int size, boolean close) {
        square(center, size).map(BlockPos::immutable).toList().forEach(pos -> {
            BlockState state = level.getBlockState(pos);
            if (close && state.isAir()) {
                level.setBlock(pos, HbmBlocks.SEAL_HATCH.get().defaultBlockState(), UPDATE_ALL);
            } else if (!close && state.is(HbmBlocks.SEAL_HATCH)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
            }
        });
    }

    private static Stream<BlockPos> square(BlockPos center, int size) {
        return BlockPos.betweenClosedStream(center.offset(-size, 0, -size), center.offset(size, 0, size));
    }
}
