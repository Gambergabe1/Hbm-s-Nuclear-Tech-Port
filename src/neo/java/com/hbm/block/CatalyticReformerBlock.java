package com.hbm.block;

import com.hbm.blockentity.CatalyticReformerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class CatalyticReformerBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<CatalyticReformerBlock> CODEC = simpleCodec(CatalyticReformerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -1, 2, 6, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public CatalyticReformerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CatalyticReformerBlock> codec() {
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

    /** The reactor at the right is taller than the rest. */
    @Override
    protected boolean fills(Vec3i offset) {
        int y = offset.getY();
        return y <= 2 || offset.getX() >= 0 || y == 3 && offset.getZ() >= 0;
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && (offset.getZ() == 0 ? Math.abs(offset.getX()) == 2 : Math.abs(offset.getX()) == 1);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CatalyticReformerBlockEntity(pos, state);
    }
}
