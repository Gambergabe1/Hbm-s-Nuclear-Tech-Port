package com.hbm.block;

import com.hbm.blockentity.KeyForgeBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class KeyForgeBlock extends AbstractMachineBlock {
    public static final MapCodec<KeyForgeBlock> CODEC = simpleCodec(KeyForgeBlock::new);

    public KeyForgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<KeyForgeBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KeyForgeBlockEntity(pos, state);
    }
}
