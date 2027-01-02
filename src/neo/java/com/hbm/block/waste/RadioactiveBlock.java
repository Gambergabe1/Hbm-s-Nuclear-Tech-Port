package com.hbm.block.waste;

import com.hbm.gas.Outgassing;
import com.hbm.radiation.Contamination;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Contaminates the chunk that it is in with as much radiation as its item gives off. */
public class RadioactiveBlock extends Block {
    public static final MapCodec<RadioactiveBlock> CODEC = simpleCodec(RadioactiveBlock::new);

    public RadioactiveBlock(Properties properties) {
        super(properties.randomTicks());
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Contamination.irradiateChunk(level, pos, state);
        Outgassing.seep(state, level, pos, random);
    }
}
