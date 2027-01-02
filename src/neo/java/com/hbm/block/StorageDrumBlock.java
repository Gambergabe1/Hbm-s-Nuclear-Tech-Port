package com.hbm.block;

import com.hbm.blockentity.StorageDrumBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class StorageDrumBlock extends AbstractMachineBlock {
    public static final MapCodec<StorageDrumBlock> CODEC = simpleCodec(StorageDrumBlock::new);

    private static final VoxelShape SHAPE = box(2.5D, 0.0D, 2.5D, 13.5D, 16.0D, 13.5D);

    public StorageDrumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<StorageDrumBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StorageDrumBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
