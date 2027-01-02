package com.hbm.block.gas;

import com.hbm.entity.effect.PoisonCloudEntity;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** Lets poison gas out as long as it gets a redstone signal. */
public final class VentBlock extends Block {
    private static final int SEAL_REACH = 50;

    @Nullable
    private final PoisonCloudEntity.Kind cloud;
    private final double spread;

    /**
     * @param cloud null for a seal, which fills the rooms next to it
     * @param spread how far from the vent the clouds appear
     */
    public VentBlock(@Nullable PoisonCloudEntity.Kind cloud, double spread, Properties properties) {
        super(properties);
        this.cloud = cloud;
        this.spread = spread;
    }

    private int interval() {
        return cloud == null ? 1 : PoisonCloudEntity.SPAWN_INTERVAL;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        check(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean movedByPiston) {
        check(level, pos);
    }

    private void check(Level level, BlockPos pos) {
        if (!level.isClientSide && level.hasNeighborSignal(pos) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, interval());
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.hasNeighborSignal(pos)) {
            return;
        }
        level.scheduleTick(pos, this, interval());
        if (cloud == null) {
            seal(level, pos, random);
            return;
        }
        Vec3 target = pos.getCenter().add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread);
        BlockPos block = BlockPos.containing(target);
        if (!level.getBlockState(block).isCollisionShapeFullBlock(level, block)) {
            PoisonCloudEntity.release(level, target, Vec3.ZERO, cloud);
        }
    }

    private void seal(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos.MutableBlockPos target = pos.mutable();
        BlockState gas = HbmBlocks.CHLORINE_GAS.get().defaultBlockState();
        for (int i = 0; i < SEAL_REACH; i++) {
            target.move(Direction.getRandom(random));
            if (!level.isLoaded(target)) {
                return;
            }
            BlockState state = level.getBlockState(target);
            if (state.is(this) || state.is(gas.getBlock())) {
                continue;
            }
            if (!state.canBeReplaced() || !level.setBlockAndUpdate(target, gas)) {
                return;
            }
        }
    }
}
