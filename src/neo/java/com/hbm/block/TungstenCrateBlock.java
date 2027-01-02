package com.hbm.block;

import com.hbm.blockentity.TungstenCrateBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public final class TungstenCrateBlock extends AbstractStorageBlock {
    public static final MapCodec<TungstenCrateBlock> CODEC = simpleCodec(TungstenCrateBlock::new);

    public TungstenCrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<TungstenCrateBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TungstenCrateBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, HbmBlockEntityTypes.CRATE_TUNGSTEN.get(), (serverLevel, pos, crateState, crate) -> crate.serverTick());
    }
}
