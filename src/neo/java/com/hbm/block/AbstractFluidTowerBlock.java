package com.hbm.block;

import com.hbm.blockentity.AbstractFluidTowerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** A machine that only deals with fluids and has no menu. */
public abstract class AbstractFluidTowerBlock extends AbstractMultiblockMachineBlock {
    protected AbstractFluidTowerBlock(Properties properties) {
        super(properties);
    }

    /** Whether pipes connect to this block of the machine. */
    public abstract boolean isPort(BlockState state);

    @Override
    protected final Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    protected final InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public final <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, serverState, blockEntity) -> {
            if (blockEntity instanceof AbstractFluidTowerBlockEntity tower) {
                tower.serverTick();
            }
        };
    }
}
