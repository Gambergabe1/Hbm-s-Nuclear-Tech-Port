package com.hbm.block.waste;

import com.hbm.radiation.Contamination;
import com.hbm.util.HbmEffectUtil;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Ground that fallout has ruined; the closer to the explosion, the darker and the more radioactive it is. */
public class WasteBlock extends Block {
    public static final int MAX_SEVERITY = 6;
    public static final IntegerProperty SEVERITY = IntegerProperty.create("meta", 0, MAX_SEVERITY);

    private final Exposure exposure;
    private final boolean irradiatesChunk;

    /** @param irradiatesChunk whether the block also contaminates the chunk that it is in */
    public WasteBlock(Properties properties, Exposure exposure, boolean irradiatesChunk) {
        super(irradiatesChunk ? properties.randomTicks() : properties);
        this.exposure = exposure;
        this.irradiatesChunk = irradiatesChunk;
        registerDefaultState(stateDefinition.any().setValue(SEVERITY, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(properties -> new WasteBlock(properties, exposure, irradiatesChunk));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SEVERITY);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        exposure.apply(entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (irradiatesChunk) {
            Contamination.irradiateChunk(level, pos, state);
        }
    }

    /** Only creatures that do not mind radiation spawn on contaminated ground. */
    public static BlockBehaviour.StateArgumentPredicate<net.minecraft.world.entity.EntityType<?>> spawnRule() {
        return (state, level, pos, type) -> type.is(HbmEffectUtil.RADIATION_IMMUNE);
    }
}
