package com.hbm.block.waste;

import com.hbm.config.RadiationConfig;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Contaminated soil that things still grow on: mushrooms turn into glowing ones, and the mycelium may spread. */
public class WasteSoilBlock extends WasteBlock {
    private final Exposure exposure;
    private final boolean mycelium;

    public WasteSoilBlock(Properties properties, Exposure exposure, boolean mycelium) {
        super(properties.randomTicks(), exposure, false);
        this.exposure = exposure;
        this.mycelium = mycelium;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(properties -> new WasteSoilBlock(properties, exposure, mycelium));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (mycelium) {
            Exposure.sicken(entity);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        BlockState plant = level.getBlockState(above);
        if (plant.is(Blocks.BROWN_MUSHROOM) || plant.is(Blocks.RED_MUSHROOM)) {
            level.setBlockAndUpdate(above, HbmBlocks.MUSH.get().defaultBlockState());
        }
        if (!mycelium || !RadiationConfig.myceliumSpreads()) {
            return;
        }
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            BlockState ground = level.getBlockState(target);
            boolean fertile = ground.is(Blocks.DIRT) || ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.MYCELIUM) || ground.is(HbmBlocks.WASTE_EARTH.get());
            if (fertile && !level.getBlockState(target.above()).canOcclude()) {
                level.setBlockAndUpdate(target, defaultBlockState());
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (mycelium || state.is(HbmBlocks.WASTE_EARTH.get())) {
            level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + random.nextDouble(), pos.getY() + 1.1D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
        }
    }
}
