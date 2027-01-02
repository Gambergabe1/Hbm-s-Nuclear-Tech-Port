package com.hbm.block.reactor;

import com.hbm.block.AbstractFrontMachineBlock;
import com.hbm.blockentity.reactor.SmallReactorBlockEntity;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** The middle of its three blocks is open to the sides. */
public final class SmallReactorBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<SmallReactorBlock> CODEC = simpleCodec(SmallReactorBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 0, 2, 0);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SmallReactorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SmallReactorBlock> codec() {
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
    public boolean isPort(BlockState state) {
        return offsetOf(state).getY() != 1;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SmallReactorBlockEntity(pos, state);
    }
}
