package com.hbm.block;

import com.hbm.blockentity.CrystallizerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class CrystallizerBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<CrystallizerBlock> CODEC = simpleCodec(CrystallizerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 6, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public CrystallizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CrystallizerBlock> codec() {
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

    /** The middle of each side at the bottom, and two connectors near the top. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return switch (offset.getY()) {
            case 0 -> offset.getX() == 0 != (offset.getZ() == 0);
            case 5 -> offset.getX() != 0 && offset.getZ() == 0;
            default -> false;
        };
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CrystallizerBlockEntity(pos, state);
    }
}
