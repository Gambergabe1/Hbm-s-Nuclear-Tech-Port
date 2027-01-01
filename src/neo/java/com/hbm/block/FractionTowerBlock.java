package com.hbm.block;

import com.hbm.blockentity.FractionTowerBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class FractionTowerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<FractionTowerBlock> CODEC = simpleCodec(FractionTowerBlock::new);
    public static final int HEIGHT = 3;
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, HEIGHT - 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public FractionTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FractionTowerBlock> codec() {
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
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && (offset.getX() == 0 || offset.getZ() == 0);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FractionTowerBlockEntity(pos, state);
    }
}
