package com.hbm.block;

import com.hbm.blockentity.collider.ColliderPlugBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** Part of the plating of a particle accelerator that brings power to it. */
public final class ColliderPlugBlock extends BaseEntityBlock {
    public static final MapCodec<ColliderPlugBlock> CODEC = simpleCodec(ColliderPlugBlock::new);

    public ColliderPlugBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ColliderPlugBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColliderPlugBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof ColliderPlugBlockEntity plug) {
                plug.serverTick();
            }
        };
    }
}
