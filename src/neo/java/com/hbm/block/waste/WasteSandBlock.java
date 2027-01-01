package com.hbm.block.waste;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Contaminated sand and gravel. */
public class WasteSandBlock extends FallingBlock {
    private final Exposure exposure;

    public WasteSandBlock(Properties properties, Exposure exposure) {
        super(properties);
        this.exposure = exposure;
        registerDefaultState(stateDefinition.any().setValue(WasteBlock.SEVERITY, 0));
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return simpleCodec(properties -> new WasteSandBlock(properties, exposure));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WasteBlock.SEVERITY);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        exposure.apply(entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getMapColor(level, pos).col | 0xFF000000;
    }
}
