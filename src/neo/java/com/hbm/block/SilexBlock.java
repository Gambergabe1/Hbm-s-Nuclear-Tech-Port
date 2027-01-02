package com.hbm.block;

import com.hbm.blockentity.SilexBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class SilexBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<SilexBlock> CODEC = simpleCodec(SilexBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 2, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SilexBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SilexBlock> codec() {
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

    /** Pipes connect left and right; the beam goes through from front to back. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getX() != 0 && offset.getY() == 1 && offset.getZ() == 0;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SilexBlockEntity(pos, state);
    }
}
