package com.hbm.block;

import com.hbm.blockentity.SolderingStationBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class SolderingStationBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<SolderingStationBlock> CODEC = simpleCodec(SolderingStationBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 1, 0, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SolderingStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SolderingStationBlock> codec() {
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
        return new SolderingStationBlockEntity(pos, state);
    }
}
