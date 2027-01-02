package com.hbm.block;

import com.hbm.blockentity.AmbientRadiationGeneratorBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class AmbientRadiationGeneratorBlock extends AbstractPassiveGeneratorBlock {
    public static final MapCodec<AmbientRadiationGeneratorBlock> CODEC = simpleCodec(AmbientRadiationGeneratorBlock::new);

    public AmbientRadiationGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<AmbientRadiationGeneratorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AmbientRadiationGeneratorBlockEntity(pos, state);
    }
}
