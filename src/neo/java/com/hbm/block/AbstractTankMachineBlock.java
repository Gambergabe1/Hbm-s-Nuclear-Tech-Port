package com.hbm.block;

import com.hbm.blockentity.AbstractTankMachineBlockEntity;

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

/** A large machine that only has tanks and no menu. */
public abstract class AbstractTankMachineBlock extends AbstractMultiblockMachineBlock {
    protected AbstractTankMachineBlock(Properties properties) {
        super(properties);
    }

    /** Whether pipes connect to this block of the machine. */
    public abstract boolean isPort(BlockState state);

    @Override
    protected final Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public final <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickingLevel, pos, tickingState, blockEntity) -> {
            if (blockEntity instanceof AbstractTankMachineBlockEntity machine) {
                if (tickingLevel.isClientSide) {
                    machine.clientTick();
                } else {
                    machine.tick();
                }
            }
        };
    }
}
