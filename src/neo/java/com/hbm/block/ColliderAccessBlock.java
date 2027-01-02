package com.hbm.block;

import com.hbm.blockentity.collider.ColliderCoreBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

/** Part of the plating of a particle accelerator that leads players, hoppers and pipes to the core behind it. */
public final class ColliderAccessBlock extends DirectionalBlock {
    public static final MapCodec<ColliderAccessBlock> CODEC = simpleCodec(ColliderAccessBlock::new);
    private static final int REACH = 2;

    public ColliderAccessBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<ColliderAccessBlock> codec() {
        return CODEC;
    }

    /** Null if there is no core behind it. */
    @Nullable
    public static ColliderCoreBlockEntity coreBehind(Level level, BlockPos pos, BlockState state) {
        for (int distance = 1; distance <= REACH; distance++) {
            BlockPos behind = pos.relative(state.getValue(FACING), distance);
            if (level.isLoaded(behind) && level.getBlockEntity(behind) instanceof ColliderCoreBlockEntity core) {
                return core;
            }
        }
        return null;
    }

    /** Hoppers and pipes at the access blocks around a core remember what they have found there. */
    static void update(Level level, BlockPos core) {
        for (Direction side : Direction.values()) {
            for (int distance = 1; distance <= REACH; distance++) {
                level.invalidateCapabilities(core.relative(side, distance));
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        ColliderCoreBlockEntity core = coreBehind(level, pos, state);
        if (core == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(core);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
