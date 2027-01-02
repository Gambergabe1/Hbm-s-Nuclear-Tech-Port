package com.hbm.block.fluid;

import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Burns its way through forests and becomes basalt, sometimes with something in it. */
public final class VolcanicLavaBlock extends ReactiveLiquidBlock {
    private static final float DAMAGE = 2.0F;
    private static final float FIRE_SECONDS = 3.0F;
    /** How far below its surface gems form. */
    private static final int GEM_DEPTH = 10;

    public VolcanicLavaBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties, true, 0.05F, 15);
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
        int lava = 0;
        int basalt = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (!level.isLoaded(neighbour)) {
                continue;
            }
            BlockState other = level.getBlockState(neighbour);
            if (other.is(this)) {
                lava++;
            } else if (other.is(HbmBlocks.BASALT.get())) {
                basalt++;
            } else {
                burn(level, neighbour, other, direction);
            }
        }
        boolean cooled = !state.getFluidState().isSource() && lava < 2 || random.nextInt(5) == 0 && lava < 5;
        if (cooled && !level.getBlockState(pos.below()).is(this)) {
            BlockState above = level.getBlockState(pos.above(GEM_DEPTH));
            boolean deep = above.is(this) || above.is(HbmBlocks.BASALT.get());
            level.setBlockAndUpdate(pos, rock(random, deep && lava < 3 && lava + basalt == 6).defaultBlockState());
        }
    }

    private static Block rock(RandomSource random, boolean gems) {
        int roll = random.nextInt(200);
        if (roll < 2) {
            return HbmBlocks.BASALT_SULFUR.get();
        }
        if (roll == 2) {
            return HbmBlocks.BASALT_ASBESTOS.get();
        }
        if (roll == 3) {
            return HbmBlocks.BASALT_FLUORITE.get();
        }
        return (gems && roll < 14 ? HbmBlocks.BASALT_GEM : HbmBlocks.BASALT).get();
    }

    private static void burn(ServerLevel level, BlockPos pos, BlockState state, Direction direction) {
        if (state.getFluidState().is(FluidTags.WATER) && isLiquid(state)) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        } else if (state.is(HbmBlocks.WASTE_LOG.get()) || state.is(HbmBlocks.WASTE_PLANKS.get())) {
            // charred already
        } else if (state.is(BlockTags.LOGS)) {
            level.setBlockAndUpdate(pos, Contamination.log(state));
        } else if (state.is(BlockTags.PLANKS)) {
            level.setBlockAndUpdate(pos, HbmBlocks.WASTE_PLANKS.get().defaultBlockState());
        } else if (state.is(BlockTags.LEAVES)) {
            level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
        } else if (direction != Direction.UP && state.ignitedByLava()) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!level.isEmptyBlock(pos.above())) {
            return;
        }
        if (random.nextInt(100) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + state.getFluidState().getOwnHeight();
            double z = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D);
            level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
        }
        if (random.nextInt(200) == 0) {
            level.playLocalSound(pos, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
        }
    }
}
