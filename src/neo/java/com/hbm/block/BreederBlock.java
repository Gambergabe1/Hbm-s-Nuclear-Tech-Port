package com.hbm.block;

import com.hbm.blockentity.BreederBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class BreederBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<BreederBlock> CODEC = simpleCodec(BreederBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 0, 2, 0);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public BreederBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<BreederBlock> codec() {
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
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new BreederBlockEntity(pos, state);
    }
}
