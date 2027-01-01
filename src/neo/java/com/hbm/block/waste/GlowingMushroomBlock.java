package com.hbm.block.waste;

import com.hbm.config.RadiationConfig;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A mushroom that thrives on radiation. Bone meal turns it into a huge one. */
public class GlowingMushroomBlock extends BushBlock implements BonemealableBlock {
    public static final MapCodec<GlowingMushroomBlock> CODEC = simpleCodec(GlowingMushroomBlock::new);
    private static final VoxelShape SHAPE = box(4.8D, 0.0D, 4.8D, 11.2D, 6.4D, 11.2D);

    public GlowingMushroomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(WasteGrassBlock.GROUND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (RadiationConfig.myceliumSpreads() && random.nextInt(5) == 0 && level.getBlockState(pos.below()).is(HbmBlocks.WASTE_EARTH.get())) {
            level.setBlockAndUpdate(pos.below(), HbmBlocks.WASTE_MYCELIUM.get().defaultBlockState());
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.4F;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
        layer(level, pos, 1);
        layer(level, pos.above(3), 1);
        layer(level, pos.above(5), 2);
        for (int y = 6; y < 9; y++) {
            layer(level, pos.above(y), 4);
        }
        layer(level, pos.above(9), 3);
        layer(level, pos.above(10), 1);
        for (int y = 0; y < 8; y++) {
            grow(level, pos.above(y), HbmBlocks.MUSH_BLOCK_STEM.get());
        }
    }

    private static void layer(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            grow(level, pos, HbmBlocks.MUSH_BLOCK.get());
        }
    }

    /** Leaves everything that is not a plant standing. */
    private static void grow(ServerLevel level, BlockPos pos, Block block) {
        BlockState state = level.getBlockState(pos);
        if (state.canBeReplaced() || state.is(net.minecraft.tags.BlockTags.LEAVES) || state.is(HbmBlocks.MUSH_BLOCK.get())) {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
        }
    }
}
