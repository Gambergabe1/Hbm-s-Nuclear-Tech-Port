package com.hbm.block.furnace;

import com.hbm.block.AbstractFrontMachineBlock;
import com.hbm.blockentity.furnace.IronFurnaceBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Two blocks wide, deep and high. */
public final class IronFurnaceBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<IronFurnaceBlock> CODEC = simpleCodec(IronFurnaceBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public IronFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<IronFurnaceBlock> codec() {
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
        return new IronFurnaceBlockEntity(pos, state);
    }
}
