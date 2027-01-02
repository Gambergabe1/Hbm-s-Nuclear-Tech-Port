package com.hbm.block.fluid;

import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Dissolves everything soft, grinds stone down and boils other liquids off. */
public final class WatzMudBlock extends ReactiveLiquidBlock {
    private static final float DAMAGE = 8.0F;
    /** Anything that withstands less is washed away. */
    private static final float SOFT = 1.2F;

    public WatzMudBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, true, 20.0F, 15);
    }

    @Override
    protected void touch(Entity entity) {
        if (!(entity instanceof LivingEntity living && HbmTags.wearsFully(living, HbmTags.CORE_PROTECTION))) {
            entity.hurt(entity.damageSources().source(HbmDamageTypes.MUD_POISONING), DAMAGE);
        }
    }

    @Override
    protected void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (level.isLoaded(neighbour)) {
                dissolve(level, neighbour, level.getBlockState(neighbour), random);
            }
        }
    }

    private static void dissolve(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.isAir() || isMolten(state)) {
            return;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.STONE_BRICKS) || state.is(Blocks.STONE_SLAB)) {
            turn(level, pos, Blocks.COBBLESTONE, 20, random);
        } else if (state.is(Blocks.COBBLESTONE) || state.is(Blocks.COBBLED_DEEPSLATE)) {
            turn(level, pos, Blocks.GRAVEL, 15, random);
        } else if (state.is(Blocks.SANDSTONE)) {
            turn(level, pos, Blocks.SAND, 5, random);
        } else if (state.is(BlockTags.TERRACOTTA)) {
            turn(level, pos, Blocks.CLAY, 10, random);
        } else if (isLiquid(state) || state.is(BlockTags.MINEABLE_WITH_AXE) || state.getBlock().getExplosionResistance() < SOFT) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void turn(ServerLevel level, BlockPos pos, Block into, int chance, RandomSource random) {
        if (random.nextInt(chance) == 0) {
            level.setBlockAndUpdate(pos, into.defaultBlockState());
        }
    }
}
