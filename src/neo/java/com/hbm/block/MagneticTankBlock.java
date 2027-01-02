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

/** Filled and emptied in the middle, from above or from below. */
public final class MagneticTankBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<MagneticTankBlock> CODEC = simpleCodec(MagneticTankBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 2, 4, 2);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public MagneticTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MagneticTankBlock> codec() {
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
        return (offset.getY() == 0 || offset.getY() == 4) && isCenter(offset.getX()) && isCenter(offset.getZ());
    }

    private static boolean isCenter(int coordinate) {
        return coordinate == 0 || coordinate == 1;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FluidTankBlockEntity(LargeTankKind.ORBUS, pos, state);
    }
}
