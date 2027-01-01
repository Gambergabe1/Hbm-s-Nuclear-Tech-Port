package com.hbm.block;

import com.hbm.blockentity.AbstractPassiveGeneratorBlockEntity;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public abstract class AbstractPassiveGeneratorBlock extends BaseEntityBlock {
    protected AbstractPassiveGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected final RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public final <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, serverState, blockEntity) -> {
            if (blockEntity instanceof AbstractPassiveGeneratorBlockEntity generator) {
                generator.serverTick();
            }
        };
    }
}
