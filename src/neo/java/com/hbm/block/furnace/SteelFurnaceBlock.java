package com.hbm.block.furnace;

import com.hbm.block.AbstractFrontMachineBlock;
import com.hbm.blockentity.furnace.SteelFurnaceBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Stands on a heater. */
public final class SteelFurnaceBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<SteelFurnaceBlock> CODEC = simpleCodec(SteelFurnaceBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SteelFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SteelFurnaceBlock> codec() {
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
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SteelFurnaceBlockEntity(pos, state);
    }
}
