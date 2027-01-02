package com.hbm.block;

import com.hbm.blockentity.MultiPurposeBombBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** TNT with something extra. */
public final class MultiPurposeBombBlock extends AbstractBombBlock {
    public static final MapCodec<MultiPurposeBombBlock> CODEC = simpleCodec(MultiPurposeBombBlock::new);
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    public MultiPurposeBombBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MultiPurposeBombBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MultiPurposeBombBlockEntity(pos, state);
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MultiPurposeBombBlockEntity bomb && bomb.detonate(level);
    }
}
