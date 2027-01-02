package com.hbm.block;

import com.hbm.gas.Outgassing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Ore that is on fire inside, and sets whoever walks on it on fire as well. */
public final class SmolderingOreBlock extends Block {
    private static final float BURNING = 3.0F;

    private final Kind kind;

    public enum Kind {
        /** Burns on every side. */
        COAL,
        /** Throws up lava. */
        PHOSPHORUS,
        /** Burns on every side, and even when it is broken. */
        OILY_COAL
    }

    public SmolderingOreBlock(Kind kind, Properties properties) {
        super(properties.randomTicks());
        this.kind = kind;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Outgassing.seep(state, level, pos, random);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        if (destroyed && !level.isClientSide && kind == Kind.OILY_COAL && !player.isCreative()) {
            level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
        }
        return destroyed;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        entity.igniteForSeconds(BURNING);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind == Kind.PHOSPHORUS) {
            if (level.isEmptyBlock(pos.above())) {
                double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
                double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
                level.addParticle(ParticleTypes.LAVA, x, pos.getY() + 1.1D, z, 0.0D, 0.0D, 0.0D);
                level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 1.1D, z, 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        for (Direction side : Direction.values()) {
            if (side == Direction.DOWN || !level.isEmptyBlock(pos.relative(side))) {
                continue;
            }
            Vec3 spot = Vec3.atCenterOf(pos).add(
                offset(side.getStepX(), random), offset(side.getStepY(), random), offset(side.getStepZ(), random));
            level.addParticle(ParticleTypes.FLAME, spot.x, spot.y, spot.z, 0.0D, 0.0D, 0.0D);
            level.addParticle(ParticleTypes.SMOKE, spot.x, spot.y, spot.z, 0.0D, 0.0D, 0.0D);
            level.addParticle(ParticleTypes.SMOKE, spot.x, spot.y, spot.z, 0.0D, 0.1D, 0.0D);
        }
    }

    /** Just off the face that it comes from, and anywhere along the other two axes. */
    private static double offset(int step, RandomSource random) {
        return step == 0 ? random.nextDouble() - 0.5D : step * (0.5D + random.nextDouble() * 0.125D);
    }
}
