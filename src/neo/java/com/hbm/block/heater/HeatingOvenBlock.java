package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.blockentity.heater.HeatingOvenBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Burns solid fuel faster than a firebox, and adds the heat from below. */
public final class HeatingOvenBlock extends AbstractHeaterBlock {
    public static final MapCodec<HeatingOvenBlock> CODEC = simpleCodec(HeatingOvenBlock::new);

    public HeatingOvenBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<HeatingOvenBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new HeatingOvenBlockEntity(pos, state);
    }
}
