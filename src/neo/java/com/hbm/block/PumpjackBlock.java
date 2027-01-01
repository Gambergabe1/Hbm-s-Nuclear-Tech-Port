package com.hbm.block;

import com.hbm.blockentity.PumpjackBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** The pump is at the origin, the rest of the machine is to the left of it. */
public final class PumpjackBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<PumpjackBlock> CODEC = simpleCodec(PumpjackBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-6, 0, -1, 0, 4, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public PumpjackBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<PumpjackBlock> codec() {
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
        return offset.getY() == 0 && offset.getZ() != 0 && (offset.getX() == -2 || offset.getX() == -4);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new PumpjackBlockEntity(pos, state);
    }
}
