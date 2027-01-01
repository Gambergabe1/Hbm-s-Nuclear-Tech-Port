package com.hbm.block;

import com.hbm.blockentity.FractionSpacerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Goes between fractioning towers that stand next to each other on different levels; it has no function. */
public final class FractionSpacerBlock extends AbstractMultiblockMachineBlock {
    public static final MapCodec<FractionSpacerBlock> CODEC = simpleCodec(FractionSpacerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 0, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public FractionSpacerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FractionSpacerBlock> codec() {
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
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -1);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FractionSpacerBlockEntity(pos, state);
    }
}
