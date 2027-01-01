package com.hbm.block;

import com.hbm.blockentity.LargeTurbineBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Power leaves it at the back, steam enters and leaves at the sides. */
public final class LargeTurbineBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<LargeTurbineBlock> CODEC = simpleCodec(LargeTurbineBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 1, 3);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public LargeTurbineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LargeTurbineBlock> codec() {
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
        return offset.getY() == 0 && (offset.getX() == 0 ? offset.getZ() == -1 || offset.getZ() == 3 : offset.getZ() == 0);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new LargeTurbineBlockEntity(pos, state);
    }
}
