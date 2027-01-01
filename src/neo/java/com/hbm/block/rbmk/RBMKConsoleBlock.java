package com.hbm.block.rbmk;

import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.registry.HbmRBMKBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class RBMKConsoleBlock extends BaseEntityBlock {
    private static final MapCodec<RBMKConsoleBlock> CODEC = simpleCodec(RBMKConsoleBlock::new);

    public RBMKConsoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKConsoleBlockEntity console) {
            player.openMenu(console, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Signal strengths 1 to 15 set every control rod from fully extracted to fully inserted. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, neighbour, neighbourPos, isMoving);
        if (level.isClientSide) {
            return;
        }
        int power = level.getBestNeighborSignal(pos);
        if (power > 0 && level.getBlockEntity(pos) instanceof RBMKConsoleBlockEntity console) {
            console.setAllControlRods((15.0D - power) / 14.0D);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RBMKConsoleBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
            type,
            HbmRBMKBlocks.RBMK_CONSOLE_BE.get(),
            (tickLevel, pos, tickState, console) -> console.serverTick()
        );
    }
}
