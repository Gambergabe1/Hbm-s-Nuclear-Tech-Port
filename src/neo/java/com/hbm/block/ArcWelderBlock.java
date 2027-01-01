package com.hbm.block;

import com.hbm.blockentity.ArcWelderBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class ArcWelderBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<ArcWelderBlock> CODEC = simpleCodec(ArcWelderBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, 0, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public ArcWelderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ArcWelderBlock> codec() {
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

    /** The lower half. */
    @Override
    public boolean isPort(BlockState state) {
        return offsetOf(state).getY() == 0;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new ArcWelderBlockEntity(pos, state);
    }
}
