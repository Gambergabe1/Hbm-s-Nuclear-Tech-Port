package com.hbm.block;

import com.hbm.machine.StructureBlueprint;

import com.mojang.serialization.MapCodec;

/** Stands at the bottom of a Watz reactor segment, right in its middle. */
public final class WatzCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<WatzCoreBlock> CODEC = simpleCodec(WatzCoreBlock::new);

    public WatzCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<WatzCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return WatzBlock.BLUEPRINT;
    }
}
