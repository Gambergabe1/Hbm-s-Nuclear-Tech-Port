package com.hbm.block;

import com.hbm.blockentity.MissileAssemblyBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Puts missile parts together at the push of a button, or every second as long as it gets a redstone signal. */
public final class MissileAssemblyBlock extends AbstractFacingMachineBlock {
    public static final MapCodec<MissileAssemblyBlock> CODEC = simpleCodec(MissileAssemblyBlock::new);
    private static final int INTERVAL = 20;

    public MissileAssemblyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MissileAssemblyBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MissileAssemblyBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (level instanceof ServerLevel serverLevel && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            assembleIfPowered(serverLevel, pos);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        assembleIfPowered(level, pos);
    }

    private void assembleIfPowered(ServerLevel level, BlockPos pos) {
        if (level.hasNeighborSignal(pos) && level.getBlockEntity(pos) instanceof MissileAssemblyBlockEntity station) {
            station.assemble();
            level.scheduleTick(pos, this, INTERVAL);
        }
    }
}
