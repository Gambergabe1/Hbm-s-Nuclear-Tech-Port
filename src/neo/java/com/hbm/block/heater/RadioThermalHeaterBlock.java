package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.blockentity.heater.RadioThermalHeaterBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Is kept warm by radioisotope pellets. */
public final class RadioThermalHeaterBlock extends AbstractHeaterBlock {
    public static final MapCodec<RadioThermalHeaterBlock> CODEC = simpleCodec(RadioThermalHeaterBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public RadioThermalHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RadioThermalHeaterBlock> codec() {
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
        return new RadioThermalHeaterBlockEntity(pos, state);
    }
}
