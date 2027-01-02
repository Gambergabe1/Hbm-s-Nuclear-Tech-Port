package com.hbm.block;

import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.safe.SafeReactor;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

/** Where players, pipes and cables get to the inside of the S.A.F.E. reactor. It faces outwards. */
public final class SafeHatchBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SafeHatchBlock> CODEC = simpleCodec(SafeHatchBlock::new);

    public SafeHatchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<SafeHatchBlock> codec() {
        return CODEC;
    }

    /** Null if there is no core behind it. */
    @Nullable
    public static SafeCoreBlockEntity coreBehind(Level level, BlockPos pos, BlockState state) {
        for (int height : SafeReactor.HATCH_HEIGHTS) {
            BlockPos behind = pos.relative(state.getValue(FACING).getOpposite(), SafeReactor.HATCH_DISTANCE).below(height);
            if (level.isLoaded(behind) && level.getBlockEntity(behind) instanceof SafeCoreBlockEntity core) {
                return core;
            }
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            SafeCoreBlockEntity core = coreBehind(level, pos, state);
            if (core != null && core.isComplete()) {
                player.openMenu(core);
            } else {
                player.sendSystemMessage(Component.translatable(core == null ? "chat.fwatz.corebad" : "chat.fwatz.structurebad"));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
}
