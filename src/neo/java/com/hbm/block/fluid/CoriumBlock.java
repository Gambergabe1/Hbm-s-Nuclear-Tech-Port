package com.hbm.block.fluid;

import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** The molten core of a reactor. It melts its way through whatever is below it until it solidifies. */
public final class CoriumBlock extends ReactiveLiquidBlock {
    private static final float DAMAGE = 200.0F;
    private static final float FIRE_SECONDS = 3.0F;
    private static final int SOLIDIFICATION_CHANCE = 10;
    /** Shallower than this, it does not spread to the sides. */
    private static final int MIN_SPREADING_AMOUNT = 3;

    public CoriumBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, true, 500.0F, 30);
    }

    @Override
    protected void touch(Entity entity) {
        entity.igniteForSeconds(FIRE_SECONDS);
        entity.hurt(entity.damageSources().source(HbmDamageTypes.RADIATION), DAMAGE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        react(state, level, pos, random);
    }

    @Override
    protected void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SOLIDIFICATION_CHANCE) == 0) {
            level.setBlockAndUpdate(pos, (state.getFluidState().isSource() ? HbmBlocks.BLOCK_CORIUM : HbmBlocks.BLOCK_CORIUM_COBBLE).get().defaultBlockState());
            return;
        }
        if (melt(level, pos.below(), random) || state.getFluidState().getAmount() < MIN_SPREADING_AMOUNT) {
            return;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            melt(level, pos.relative(direction), random);
        }
    }

    /** Returns whether there is room for the corium now. The tougher a block is, the longer it lasts. */
    private static boolean melt(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || isLiquid(state)) {
            return true;
        }
        if (state.getDestroySpeed(level, pos) < 0.0F || state.is(HbmBlocks.BLOCK_CORIUM.get()) || state.is(HbmBlocks.BLOCK_CORIUM_COBBLE.get())) {
            return false;
        }
        int toughness = (int) (Math.sqrt(state.getBlock().getExplosionResistance()) * 2.0D);
        if (toughness > 1 && random.nextInt(toughness) != 0) {
            return false;
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        return true;
    }
}
