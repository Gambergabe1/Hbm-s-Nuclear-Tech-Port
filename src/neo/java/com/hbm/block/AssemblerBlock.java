package com.hbm.block;

import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class AssemblerBlock extends AbstractTemplateMachineBlock {
    public static final MapCodec<AssemblerBlock> CODEC = simpleCodec(AssemblerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -2, 2, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public AssemblerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<AssemblerBlock> codec() {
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
        return HbmSoundEvents.BLOCK_ASSEMBLEROPERATE;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new AssemblerBlockEntity(pos, state);
    }
}
