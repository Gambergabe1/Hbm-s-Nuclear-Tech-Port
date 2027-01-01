package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.blockentity.heater.HeatExchangerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Takes the heat out of hot fluids. */
public final class HeatExchangerBlock extends AbstractHeaterBlock {
    public static final MapCodec<HeatExchangerBlock> CODEC = simpleCodec(HeatExchangerBlock::new);

    public HeatExchangerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<HeatExchangerBlock> codec() {
        return CODEC;
    }

    /** The corners. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getX() != 0 && offset.getZ() != 0;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new HeatExchangerBlockEntity(pos, state);
    }
}
