package com.hbm.block;

import com.hbm.entity.projectile.VolcanicBombEntity;
import com.hbm.registry.HbmFluids;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;

/** The heart of a volcano. It melts its way up and down and throws out lava. */
public final class VolcanoCoreBlock extends Block {
    public static final MapCodec<VolcanoCoreBlock> CODEC = simpleCodec(VolcanoCoreBlock::new);
    /** Whether it makes a mountain. */
    public static final BooleanProperty GROWING = BooleanProperty.create("growing");
    /** Whether it dies out eventually. */
    public static final BooleanProperty EXTINGUISHING = BooleanProperty.create("extinguishing");

    private static final int INTERVAL = 5;
    private static final float CHANNEL_BLAST = 7.0F;
    private static final float CHAMBER_BLAST = 10.0F;
    private static final int CHANNEL_HEIGHT = 15;
    private static final int LAVA_REACH = 10;
    private static final int BOMBS = 3;
    private static final int MAX_HEIGHT = 200;
    /** About 250 times per hour. */
    private static final double GROWTH_CHANCE = 0.007D;
    /** About once every two hours. */
    private static final double EXTINCTION_CHANCE = 0.00003D;
    private static final ExplosionDamageCalculator HARMLESS = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return false;
        }
    };

    public VolcanoCoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GROWING, false).setValue(EXTINGUISHING, false));
    }

    @Override
    protected MapCodec<VolcanoCoreBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GROWING, EXTINGUISHING);
    }

    private static BlockState lava() {
        return HbmFluids.VOLCANIC_LAVA_FLUID.source().get().defaultFluidState().createLegacyBlock();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, INTERVAL);
        Vec3 center = pos.getCenter();
        melt(level, center.add(0.0D, random.nextInt(CHANNEL_HEIGHT) + 1.0D, 0.0D), CHANNEL_BLAST);
        int depth = random.nextInt(pos.getY() - level.getMinBuildHeight() + 1);
        melt(level, center.add(random.nextGaussian() * 3.0D, -depth, random.nextGaussian() * 3.0D), CHAMBER_BLAST);

        BlockPos rising = pos.offset(random.nextIntBetweenInclusive(-LAVA_REACH, LAVA_REACH), random.nextInt(LAVA_REACH + 1), random.nextIntBetweenInclusive(-LAVA_REACH, LAVA_REACH));
        if (level.isEmptyBlock(rising) && level.getBlockState(rising.below()).is(lava().getBlock())) {
            level.setBlockAndUpdate(rising, lava());
        }
        for (int i = 0; i < BOMBS; i++) {
            VolcanicBombEntity.launch(level, center.add(0.0D, 1.0D, 0.0D), new Vec3(random.nextGaussian() * 0.2D, 2.0D + random.nextDouble(), random.nextGaussian() * 0.2D));
        }
        level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, center.x, center.y + 10.0D, center.z, 10, 2.0D, 2.0D, 2.0D, 0.05D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, center.x, center.y + 10.0D, center.z, 30, 3.0D, 5.0D, 3.0D, 0.1D);
        develop(state, level, pos, random);
    }

    private void develop(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean growing = state.getValue(GROWING);
        boolean canGrow = growing && pos.getY() < MAX_HEIGHT;
        boolean extinguishing = state.getValue(EXTINGUISHING);
        if (!canGrow && !extinguishing || random.nextDouble() >= (growing ? GROWTH_CHANCE : EXTINCTION_CHANCE)) {
            return;
        }
        if (!canGrow) {
            level.setBlockAndUpdate(pos, lava());
            return;
        }
        BlockPos above = pos.above();
        for (BlockPos target : BlockPos.betweenClosed(above.offset(-1, -1, -1), above.offset(1, 1, 1))) {
            level.setBlockAndUpdate(target, target.equals(above) ? state : lava());
        }
    }

    /** An explosion that leaves lava instead of holes. */
    public static void melt(ServerLevel level, Vec3 pos, float radius) {
        Explosion explosion = new Explosion(
            level, null, null, HARMLESS, pos.x, pos.y, pos.z, radius, false, Explosion.BlockInteraction.KEEP,
            ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE);
        explosion.explode();
        BlockState lava = lava();
        for (BlockPos target : explosion.getToBlow()) {
            if (!level.isEmptyBlock(target) && !level.getBlockState(target).is(lava.getBlock())) {
                level.setBlock(target, lava, Block.UPDATE_ALL);
            }
        }
    }
}
