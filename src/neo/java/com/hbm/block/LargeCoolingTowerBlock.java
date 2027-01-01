package com.hbm.block;

import com.hbm.blockentity.LargeCoolingTowerBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class LargeCoolingTowerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<LargeCoolingTowerBlock> CODEC = simpleCodec(LargeCoolingTowerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-4, 0, -4, 4, 12, 4);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public LargeCoolingTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LargeCoolingTowerBlock> codec() {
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
        return new Vec3i(0, 0, -4);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        int x = Math.abs(offset.getX());
        int z = Math.abs(offset.getZ());
        return offset.getY() == 0 && (x == 4 && (z == 0 || z == 3) || z == 4 && (x == 0 || x == 3));
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new LargeCoolingTowerBlockEntity(pos, state);
    }
}
