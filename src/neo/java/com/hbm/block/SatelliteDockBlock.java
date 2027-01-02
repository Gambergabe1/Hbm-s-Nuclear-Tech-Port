package com.hbm.block;

import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Where mining satellites send their rockets. */
public final class SatelliteDockBlock extends AbstractMultiblockMachineBlock {
    public static final MapCodec<SatelliteDockBlock> CODEC = simpleCodec(SatelliteDockBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 0, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    private static final VoxelShape CENTER_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D);
    private static final VoxelShape EDGE_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    public SatelliteDockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SatelliteDockBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected IntegerProperty partProperty() {
        return PART;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return isOrigin(state) ? CENTER_SHAPE : EDGE_SHAPE;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SatelliteDockBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, serverState, blockEntity) -> {
            if (blockEntity instanceof SatelliteDockBlockEntity dock) {
                dock.serverTick();
            }
        };
    }
}
