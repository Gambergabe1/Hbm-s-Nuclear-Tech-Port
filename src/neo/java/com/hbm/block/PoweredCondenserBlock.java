package com.hbm.block;

import com.hbm.blockentity.PoweredCondenserBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class PoweredCondenserBlock extends AbstractTankMachineBlock {
    public static final MapCodec<PoweredCondenserBlock> CODEC = simpleCodec(PoweredCondenserBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-3, 0, -1, 3, 2, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public PoweredCondenserBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<PoweredCondenserBlock> codec() {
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
        int x = Math.abs(offset.getX());
        return offset.getY() == 1 && (x == 3 && offset.getZ() == 0 || x == 1 && offset.getZ() != 0);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new PoweredCondenserBlockEntity(pos, state);
    }
}
