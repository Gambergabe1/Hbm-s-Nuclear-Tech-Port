package com.hbm.block.waste;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Soil so cold that it numbs whoever walks on it. */
public class FrozenGrassBlock extends Block {
    public static final MapCodec<FrozenGrassBlock> CODEC = simpleCodec(FrozenGrassBlock::new);

    public FrozenGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        Exposure.chill(entity);
        super.stepOn(level, pos, state, entity);
    }
}
