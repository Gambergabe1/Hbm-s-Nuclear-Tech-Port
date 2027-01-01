package com.hbm.block.rbmk;

import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmRBMKBlocks;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** What a melted reactor leaves behind. Hot debris cools down over time, faster next to boron sand. */
public class RBMKDebrisBlock extends Block {
    public enum Type {
        COLD,
        BURNING,
        RADIATING,
        DIGAMMA
    }

    private static final double RANGE = 32.0D;

    private final Type type;

    public RBMKDebrisBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (type != Type.COLD) {
            level.scheduleTick(pos, this, delay(level.random));
        }
    }

    private int delay(RandomSource random) {
        return (type == Type.BURNING ? 100 : 20) + random.nextInt(20);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean cooled = switch (type) {
            case COLD -> true;
            case BURNING -> burn(level, pos, random);
            case RADIATING -> radiate(state, level, pos, random);
            case DIGAMMA -> {
                spreadDigamma(level, pos);
                yield false;
            }
        };
        if (!cooled) {
            level.scheduleTick(pos, this, delay(random));
        }
    }

    private boolean burn(ServerLevel level, BlockPos pos, RandomSource random) {
        flicker(level, pos, random);
        HbmEffectUtil.radiate(level, pos.getCenter(), RANGE, 0.0F, 50.0F);
        if (random.nextInt(touchesBoron(level, pos, random) ? 10 : 100) != 0) {
            return false;
        }
        level.setBlockAndUpdate(pos, HbmRBMKBlocks.PRIBRIS.get().defaultBlockState());
        return true;
    }

    private boolean radiate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int chance = touchesBoron(level, pos, random) ? 25 : 1000;
        HbmEffectUtil.radiate(level, pos.getCenter(), RANGE, 100.0F * chance, 40.0F * chance);
        flicker(level, pos, random);
        if (random.nextInt(chance) != 0) {
            return false;
        }

        int age = state.getValue(Radiating.AGE);
        if (age < Radiating.MAX_AGE) {
            level.setBlock(pos, state.setValue(Radiating.AGE, age + 1), Block.UPDATE_CLIENTS);
            return false;
        }
        level.setBlockAndUpdate(pos, HbmRBMKBlocks.PRIBRIS_BURNING.get().defaultBlockState());
        return true;
    }

    private void spreadDigamma(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            BlockState state = level.getBlockState(neighbour);
            boolean debris = state.getBlock() instanceof RBMKDebrisBlock && !state.is(this);
            if (debris || state.is(HbmBlocks.BLOCK_CORIUM.get()) || isCorium(state)) {
                level.setBlockAndUpdate(neighbour, defaultBlockState());
            }
        }
    }

    private static boolean isCorium(BlockState state) {
        return state.getBlock() instanceof LiquidBlock
            && state.is(HbmFluids.CORIUM_FLUID.block().get());
    }

    private static boolean touchesBoron(ServerLevel level, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.relative(Direction.getRandom(random))).is(HbmBlocks.SAND_BORON.get());
    }

    private static void flicker(ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D, 12, 0.3D, 0.2D, 0.3D, 0.02D);
        level.playSound(
            null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F
        );
    }

    /** Smoldering debris has to cool down sixteen times before it only burns. */
    public static class Radiating extends RBMKDebrisBlock {
        public static final int MAX_AGE = 15;
        public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);

        public Radiating(Properties properties) {
            super(properties, Type.RADIATING);
            registerDefaultState(stateDefinition.any().setValue(AGE, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AGE);
        }

        @Override
        protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
            if (!oldState.is(this)) {
                super.onPlace(state, level, pos, oldState, isMoving);
            }
        }
    }
}
