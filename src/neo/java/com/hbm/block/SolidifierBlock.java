package com.hbm.block;

import com.hbm.blockentity.SolidifierBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class SolidifierBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<SolidifierBlock> CODEC = simpleCodec(SolidifierBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 3, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SolidifierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SolidifierBlock> codec() {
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
        boolean middle = offset.getX() == 0 && offset.getZ() == 0;
        return switch (offset.getY()) {
            case 0, 3 -> middle;
            case 1 -> offset.getX() == 0 != (offset.getZ() == 0);
            default -> false;
        };
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SolidifierBlockEntity(pos, state);
    }
}
