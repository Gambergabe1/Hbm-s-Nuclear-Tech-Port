package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.mojang.serialization.MapCodec;

/** Stands at the bottom of the fusion reactor, right in its middle. */
public final class FusionReactorCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<FusionReactorCoreBlock> CODEC = simpleCodec(FusionReactorCoreBlock::new);

    public FusionReactorCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FusionReactorCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return FusionReactorBlock.BLUEPRINT;
    }
}
