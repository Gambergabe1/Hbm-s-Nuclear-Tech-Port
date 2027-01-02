package com.hbm.block.fluid;

import com.hbm.radiation.ChunkRadiation;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Turns stone and molten things into sellafite. Nothing can be dropped on it to cover it. */
public final class ToxicWasteBlock extends ReactiveLiquidBlock {
    private static final int LEAK_CHANCE = 15;
    private static final float LEAK = 300.0F;
    private static final float LEAK_LIMIT = 3_000.0F;

    public ToxicWasteBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, false, 50.0F, 15);
    }

    @Override
    protected void touch(Entity entity) {
        if (entity instanceof FallingBlockEntity) {
            entity.discard();
        }
    }

    @Override
    protected void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(LEAK_CHANCE) == 0) {
            ChunkRadiation.increase(level, pos, LEAK, LEAK_LIMIT);
        }
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (level.isLoaded(neighbour) && melts(level.getBlockState(neighbour))) {
                // Rather than eating its way up, it is buried.
                level.setBlockAndUpdate(direction == Direction.UP ? pos : neighbour, sellafite(random));
                if (direction == Direction.UP) {
                    return;
                }
            }
        }
    }

    private static boolean melts(BlockState state) {
        return isMolten(state) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(HbmBlocks.SELLAFIELD_SLAKED.get())
            || state.is(HbmBlocks.SELLAFIELD_0.get()) || state.is(HbmBlocks.SELLAFIELD_1.get());
    }

    private static BlockState sellafite(RandomSource random) {
        float roll = random.nextFloat();
        return Contamination.sellafite(roll < 0.2F ? 5 : roll < 0.6F ? 4 : 3, random);
    }
}
