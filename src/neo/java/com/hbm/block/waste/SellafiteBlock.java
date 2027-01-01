package com.hbm.block.waste;

import com.hbm.radiation.Contamination;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Stone that a nuclear fireball has melted. It comes in four looks and contaminates the chunk that it is in. */
public class SellafiteBlock extends Block {
    public static final MapCodec<SellafiteBlock> CODEC = simpleCodec(SellafiteBlock::new);
    private static final int LOOKS = 4;
    private static final IntegerProperty LOOK = IntegerProperty.create("meta", 0, LOOKS - 1);

    public SellafiteBlock(Properties properties) {
        super(properties.randomTicks());
        registerDefaultState(stateDefinition.any().setValue(LOOK, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOK);
    }

    public BlockState randomState(RandomSource random) {
        return defaultBlockState().setValue(LOOK, random.nextInt(LOOKS));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return randomState(context.getLevel().random);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Contamination.irradiateChunk(level, pos, state);
    }
}
