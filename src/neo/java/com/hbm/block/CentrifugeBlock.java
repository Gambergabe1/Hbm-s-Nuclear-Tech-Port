package com.hbm.block;

import com.hbm.blockentity.CentrifugeBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class CentrifugeBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<CentrifugeBlock> CODEC = simpleCodec(CentrifugeBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, 0, 0, 3, 0);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public CentrifugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CentrifugeBlock> codec() {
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
        return HbmSoundEvents.BLOCK_CENTRIFUGE_OPERATE;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CentrifugeBlockEntity(pos, state);
    }
}
