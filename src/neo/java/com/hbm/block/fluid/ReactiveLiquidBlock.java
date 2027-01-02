package com.hbm.block.fluid;

import com.hbm.attachment.HbmAttachmentAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

/** A liquid that irradiates whoever falls into it and does something to the blocks around it. */
public abstract class ReactiveLiquidBlock extends LiquidBlock {
    /** As tough to wade through as a cobweb. */
    private static final Vec3 THICK = new Vec3(0.25D, 0.05D, 0.25D);

    private final boolean molten;
    private final float radiation;
    private final int reactionDelay;

    /**
     * @param molten        whether water turns into rock when it touches it
     * @param radiation     how many rads a creature takes each tick
     * @param reactionDelay how long it takes until it reacts to a change next to it
     */
    protected ReactiveLiquidBlock(FlowingFluid fluid, Properties properties, boolean molten, float radiation, int reactionDelay) {
        super(fluid, properties);
        this.molten = molten;
        this.radiation = radiation;
        this.reactionDelay = reactionDelay;
    }

    protected static boolean isLiquid(BlockState state) {
        return state.getBlock() instanceof LiquidBlock;
    }

    protected static boolean isMolten(BlockState state) {
        return state.getBlock() instanceof ReactiveLiquidBlock liquid ? liquid.molten : state.is(Blocks.LAVA);
    }

    /** Called some time after the liquid got here or something next to it changed. */
    protected abstract void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random);

    protected boolean isThick() {
        return true;
    }

    /** What else it does to an entity, on the server. */
    protected void touch(Entity entity) {
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (isThick()) {
            entity.makeStuckInBlock(state, THICK);
        }
        if (!level.isClientSide) {
            touch(entity);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                HbmAttachmentAccess.living(living).increaseRads(radiation);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        level.scheduleTick(pos, this, reactionDelay);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        level.scheduleTick(pos, this, reactionDelay);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        react(state, level, pos, random);
    }
}
