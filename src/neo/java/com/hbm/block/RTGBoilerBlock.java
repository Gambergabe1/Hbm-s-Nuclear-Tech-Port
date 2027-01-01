package com.hbm.block;

import com.hbm.blockentity.RTGBoilerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public final class RTGBoilerBlock extends AbstractLitFacingMachineBlock {
    public static final MapCodec<RTGBoilerBlock> CODEC = simpleCodec(RTGBoilerBlock::new);

    public RTGBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RTGBoilerBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RTGBoilerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
