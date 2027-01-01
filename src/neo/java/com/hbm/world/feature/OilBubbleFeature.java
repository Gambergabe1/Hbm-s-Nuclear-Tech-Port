package com.hbm.world.feature;

import com.hbm.registry.HbmBlocks;
import com.hbm.world.feature.config.OilBubbleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class OilBubbleFeature extends Feature<OilBubbleConfig> {
    public OilBubbleFeature() {
        super(OilBubbleConfig.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<OilBubbleConfig> context) {
        WorldGenLevel world = context.level();
        BlockPos centerPos = context.origin();
        OilBubbleConfig config = context.config();

        int x = centerPos.getX();
        int y = centerPos.getY();
        int z = centerPos.getZ();
        int radius = config.radius().sample(context.random());
        int r2 = radius * radius;
        int r22 = r2 / 2;
        boolean placed = false;
        BlockState ore = config.block().orElseGet(HbmBlocks.ORE_OIL).defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for(int xx = -radius; xx < radius; xx++) {
            int X = xx + x;
            int XX = xx * xx;
            for(int yy = -radius; yy < radius; yy++) {
                int Y = yy + y;
                int YY = XX + yy * yy * 3;
                for(int zz = -radius; zz < radius; zz++) {
                    int Z = zz + z;
                    int ZZ = YY + zz * zz;
                    // Features may only reach into the chunks next to their own.
                    if(ZZ < r22 && Math.abs((X >> 4) - (x >> 4)) <= 1 && Math.abs((Z >> 4) - (z >> 4)) <= 1) {
                        pos.set(X, Y, Z);
                        BlockState stateAtPos = world.getBlockState(pos);
                        if(isReplaceable(config, stateAtPos)) {
                            world.setBlock(pos, ore, 3);
                            placed = true;
                        }
                    }
                }
            }
        }
        return placed;
    }

    private static boolean isReplaceable(OilBubbleConfig config, BlockState state) {
        return config.replaceable().map(state::is).orElseGet(() -> state.is(BlockTags.STONE_ORE_REPLACEABLES) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES));
    }
}
