package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.blockentity.heater.FireboxBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Burns solid fuel. */
public final class FireboxBlock extends AbstractHeaterBlock {
    public static final MapCodec<FireboxBlock> CODEC = simpleCodec(FireboxBlock::new);

    public FireboxBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FireboxBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FireboxBlockEntity(pos, state);
    }
}
