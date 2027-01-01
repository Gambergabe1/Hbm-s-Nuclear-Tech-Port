package com.hbm.block;

import com.hbm.blockentity.CokerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Stands on a heater; its tower reaches 23 blocks up. */
public final class CokerBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<CokerBlock> CODEC = simpleCodec(CokerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -2, 2, 22, 2);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public CokerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CokerBlock> codec() {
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
        return new Vec3i(0, 0, -1);
    }

    /** A slim tower in a wider frame that stands on four legs. */
    @Override
    protected boolean fills(Vec3i offset) {
        int x = Math.abs(offset.getX());
        int z = Math.abs(offset.getZ());
        int y = offset.getY();
        return x <= 1 && z <= 1 || y >= 1 && y <= 6 || y == 0 && x == 2 && z == 2;
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && Math.abs(offset.getX()) == 1 && Math.abs(offset.getZ()) == 1;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CokerBlockEntity(pos, state);
    }
}
