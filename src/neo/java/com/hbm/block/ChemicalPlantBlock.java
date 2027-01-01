package com.hbm.block;

import com.hbm.blockentity.ChemicalPlantBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class ChemicalPlantBlock extends AbstractTemplateMachineBlock {
    public static final MapCodec<ChemicalPlantBlock> CODEC = simpleCodec(ChemicalPlantBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -2, 2, 2, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public ChemicalPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ChemicalPlantBlock> codec() {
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
    protected SoundEvent operatingSound() {
        return HbmSoundEvents.BLOCK_CHEMPLANT_OPERATE;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new ChemicalPlantBlockEntity(pos, state);
    }
}
