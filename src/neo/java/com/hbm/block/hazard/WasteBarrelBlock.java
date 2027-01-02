package com.hbm.block.hazard;

import com.hbm.block.FluidBarrelBlock;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A barrel of nuclear waste. It leaks radiation, and contaminates the whole area if it is blown up. */
public final class WasteBarrelBlock extends Block {
    private static final int INTERVAL = 20;
    private static final int SPILL_CHANCE = 3;
    private static final float EXPLOSION = 18.0F;
    private static final int SPOILED_RADIUS = 25;
    private static final float SPILLED_RADIATION = 35.0F;
    private static final float SPILLED_LIMIT = 1500.0F;

    private final float radiation;
    private final float limit;

    /**
     * @param radiation how much it adds to the chunk every second
     * @param limit     when it stops adding more
     */
    public WasteBarrelBlock(float radiation, float limit, Properties properties) {
        super(properties);
        this.radiation = radiation;
        this.limit = limit;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FluidBarrelBlock.SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiation.increase(level, pos, radiation, limit);
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos origin = pos.immutable();
            serverLevel.getServer().tell(new TickTask(serverLevel.getServer().getTickCount(), () -> burst(serverLevel, origin)));
        }
    }

    private static void burst(ServerLevel level, BlockPos pos) {
        if (level.random.nextInt(SPILL_CHANCE) == 0) {
            level.setBlockAndUpdate(pos, HbmFluids.TOXIC_FLUID.block().get().defaultBlockState());
        } else {
            level.explode(null, pos.getX(), pos.getY(), pos.getZ(), EXPLOSION, Level.ExplosionInteraction.TNT);
        }
        Contamination.spoil(level, pos, SPOILED_RADIUS);
        ChunkRadiation.increase(level, pos, SPILLED_RADIATION, SPILLED_LIMIT);
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + random.nextFloat() * 0.5F + 0.25F, pos.getY() + 1.1F, pos.getZ() + random.nextFloat() * 0.5F + 0.25F, 0.0D, 0.0D, 0.0D);
    }
}
