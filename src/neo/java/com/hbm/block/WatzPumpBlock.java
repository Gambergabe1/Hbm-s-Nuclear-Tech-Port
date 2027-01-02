package com.hbm.block;

import com.hbm.blockentity.WatzPumpBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Starts the Watz reactor below it when there is a redstone signal on top. */
public final class WatzPumpBlock extends AbstractMultiblockMachineBlock {
    public static final MapCodec<WatzPumpBlock> CODEC = simpleCodec(WatzPumpBlock::new);
    public static final int HEIGHT = 2;
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 0, HEIGHT - 1, 0);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public WatzPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WatzPumpBlock> codec() {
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
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new WatzPumpBlockEntity(pos, state);
    }
}
