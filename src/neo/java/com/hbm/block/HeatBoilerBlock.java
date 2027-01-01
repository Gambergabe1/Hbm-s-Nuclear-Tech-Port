package com.hbm.block;

import com.hbm.blockentity.HeatBoilerBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Stands on a heater and boils whatever it is filled with. */
public final class HeatBoilerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<HeatBoilerBlock> CODEC = simpleCodec(HeatBoilerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 3, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public HeatBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<HeatBoilerBlock> codec() {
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
        return offset.getZ() == 0 && switch (offset.getY()) {
            case 0 -> offset.getX() != 0;
            case 3 -> offset.getX() == 0;
            default -> false;
        };
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new HeatBoilerBlockEntity(pos, state);
    }
}
