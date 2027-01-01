package com.hbm.block;

import com.hbm.blockentity.CatalyticCrackerBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;

public final class CatalyticCrackerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<CatalyticCrackerBlock> CODEC = simpleCodec(CatalyticCrackerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-3, 0, -3, 2, 14, 3);
    /** The base, the two halves of the tower, its head and the machinery at its foot. */
    private static final List<BoundingBox> SHAPE = List.of(
        new BoundingBox(-3, 0, -3, 2, 0, 3),
        new BoundingBox(0, 1, 1, 2, 8, 3),
        new BoundingBox(-1, 0, -3, 2, 13, 0),
        new BoundingBox(0, 13, -2, 1, 14, -1),
        new BoundingBox(-3, 1, -3, -1, 3, 2)
    );
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public CatalyticCrackerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CatalyticCrackerBlock> codec() {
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
    protected boolean fills(Vec3i offset) {
        return SHAPE.stream().anyMatch(box -> box.isInside(offset));
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -3);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && (
            Math.abs(offset.getZ()) == 3 && (offset.getX() == 1 || offset.getX() == -2)
                || Math.abs(offset.getZ()) == 2 && (offset.getX() == 2 || offset.getX() == -3)
        );
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CatalyticCrackerBlockEntity(pos, state);
    }
}
