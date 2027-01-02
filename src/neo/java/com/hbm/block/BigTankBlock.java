package com.hbm.block;

import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.machine.LargeTankKind;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Round, so its box has no corners. */
public final class BigTankBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<BigTankBlock> CODEC = simpleCodec(BigTankBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -2, 2, 4, 2);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public BigTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<BigTankBlock> codec() {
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
        return new Vec3i(0, 0, -2);
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return Math.abs(offset.getX()) != 2 || Math.abs(offset.getZ()) != 2;
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && Math.abs(offset.getX() * offset.getZ()) == 2;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FluidTankBlockEntity(LargeTankKind.BAT9000, pos, state);
    }
}
