package com.hbm.block;

import com.hbm.blockentity.CoolingTowerBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class CoolingTowerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<CoolingTowerBlock> CODEC = simpleCodec(CoolingTowerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -2, 2, 18, 2);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public CoolingTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CoolingTowerBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected PartCoordinates coordinates() {
        return COORDINATES;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -2);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        int distance = Math.abs(offset.getX()) + Math.abs(offset.getZ());
        return offset.getY() == 0 && (offset.getX() == 0 || offset.getZ() == 0) && distance == 2;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CoolingTowerBlockEntity(pos, state);
    }
}
