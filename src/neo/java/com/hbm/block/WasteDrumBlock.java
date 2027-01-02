package com.hbm.block;

import com.hbm.blockentity.WasteDrumBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class WasteDrumBlock extends AbstractMachineBlock {
    public static final MapCodec<WasteDrumBlock> CODEC = simpleCodec(WasteDrumBlock::new);

    public WasteDrumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WasteDrumBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WasteDrumBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
