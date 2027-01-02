package com.hbm.block.gas;

import com.hbm.gas.Outgassing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Lets gas out now and then. Which one is in the data map {@code outgassing}. */
public final class OutgassingBlock extends DropExperienceBlock {
    public OutgassingBlock(int experience, Properties properties) {
        super(ConstantInt.of(experience), properties.randomTicks());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Outgassing.seep(state, level, pos, random);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        Outgassing outgassing = Outgassing.of(state);
        if (outgassing != null && outgassing.walking() > 0.0F && level.isEmptyBlock(pos.above())) {
            if (level instanceof ServerLevel serverLevel) {
                if (level.random.nextFloat() < outgassing.walking()) {
                    Outgassing.fill(serverLevel, pos.above(), outgassing.state());
                }
            } else {
                for (int i = 0; i < 5; i++) {
                    level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + level.random.nextDouble(), pos.getY() + 1.1D, pos.getZ() + level.random.nextDouble(), 0.0D, 0.0D, 0.0D);
                }
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel && Outgassing.of(state) instanceof Outgassing outgassing && outgassing.disturbed()) {
            for (Direction side : Direction.values()) {
                Outgassing.fill(serverLevel, pos.relative(side), outgassing.state());
            }
        }
        super.neighborChanged(state, level, pos, neighbour, neighbourPos, movedByPiston);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level instanceof ServerLevel serverLevel && Outgassing.of(defaultBlockState()) instanceof Outgassing outgassing) {
            outgassing.release(serverLevel, pos);
        }
    }
}
