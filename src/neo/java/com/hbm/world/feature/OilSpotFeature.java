package com.hbm.world.feature;

import com.hbm.block.DeadPlantBlock;
import com.hbm.registry.HbmBlocks;
import com.hbm.world.feature.config.OilSpotConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import org.jetbrains.annotations.Nullable;

public class OilSpotFeature extends Feature<OilSpotConfig> {
    public OilSpotFeature() {
        super(OilSpotConfig.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<OilSpotConfig> context) {
        WorldGenLevel world = context.level();
        BlockPos centerPos = context.origin();
        RandomSource random = context.random();
        OilSpotConfig config = context.config();

        boolean placed = false;
        int x = centerPos.getX();
        int z = centerPos.getZ();

        for (int i = 0; i < config.count(); i++) {
            int rX = x + (int) Math.round(random.nextGaussian() * config.width());
            int rZ = z + (int) Math.round(random.nextGaussian() * config.width());
            // Features may only reach into the chunks next to their own.
            if (Math.abs((rX >> 4) - (x >> 4)) > 1 || Math.abs((rZ >> 4) - (z >> 4)) > 1) {
                continue;
            }
            placed |= spoil(world, rX, rZ, random);
        }
        return placed;
    }

    /** Turns the ground below plants and leaves oily. Returns whether it was something that can be spoiled. */
    public static boolean spoil(WorldGenLevel world, int x, int z, RandomSource random) {
        BlockPos pos = new BlockPos(x, world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
        BlockState oily = pos.getY() < world.getMinBuildHeight() ? null : oilyGround(world.getBlockState(pos), random);
        if (oily == null) {
            return false;
        }
        // The plant goes first: it would not survive the change of its ground.
        killPlant(world, pos.above(), random);
        world.setBlock(pos, oily, 2);
        return true;
    }

    @Nullable
    private static BlockState oilyGround(BlockState ground, RandomSource random) {
        if (ground.is(BlockTags.DIRT)) {
            return (random.nextInt(10) == 0 ? HbmBlocks.DIRT_OILY : HbmBlocks.DIRT_DEAD).get().defaultBlockState();
        }
        if (ground.is(Blocks.SAND) || ground.is(HbmBlocks.ORE_OIL_SAND.get())) {
            return HbmBlocks.SAND_DIRTY.get().defaultBlockState();
        }
        if (ground.is(Blocks.RED_SAND)) {
            return HbmBlocks.SAND_DIRTY_RED.get().defaultBlockState();
        }
        return ground.is(Blocks.STONE) ? HbmBlocks.STONE_CRACKED.get().defaultBlockState() : null;
    }

    private static void killPlant(WorldGenLevel world, BlockPos pos, RandomSource random) {
        BlockState plant = world.getBlockState(pos);
        if (!(plant.getBlock() instanceof BushBlock) || plant.getBlock() instanceof DeadPlantBlock || !plant.getFluidState().isEmpty()) {
            return;
        }
        BlockState dead;
        if (plant.getBlock() instanceof TallGrassBlock) {
            dead = random.nextInt(10) != 0 ? Blocks.AIR.defaultBlockState()
                : (plant.is(Blocks.FERN) ? HbmBlocks.PLANT_DEAD_FERN : HbmBlocks.PLANT_DEAD_GRASS).get().defaultBlockState();
        } else if (plant.getBlock() instanceof FlowerBlock) {
            dead = HbmBlocks.PLANT_DEAD_FLOWER.get().defaultBlockState();
        } else if (plant.getBlock() instanceof DoublePlantBlock) {
            world.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
            dead = HbmBlocks.PLANT_DEAD_BIG_FLOWER.get().defaultBlockState();
        } else {
            dead = HbmBlocks.PLANT_DEAD_GENERIC.get().defaultBlockState();
        }
        world.setBlock(pos, dead, 2);
    }
}
