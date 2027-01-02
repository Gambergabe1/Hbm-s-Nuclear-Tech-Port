package com.hbm.block;

import com.hbm.blockentity.FactoryCoreBlockEntity;
import com.hbm.factory.FactoryTier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FactoryCoreBlock extends AbstractHatchedCoreBlock {
    public static final MapCodec<FactoryCoreBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        FactoryTier.CODEC.fieldOf("tier").forGetter(FactoryCoreBlock::tier)
    ).apply(instance, FactoryCoreBlock::new));

    private final FactoryTier tier;

    public FactoryCoreBlock(Properties properties, FactoryTier tier) {
        super(properties, 1);
        this.tier = tier;
    }

    public FactoryTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<FactoryCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FactoryCoreBlockEntity(pos, state);
    }
}
