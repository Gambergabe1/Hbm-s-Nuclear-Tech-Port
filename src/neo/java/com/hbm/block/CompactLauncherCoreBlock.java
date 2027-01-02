package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.mojang.serialization.MapCodec;


/** Stands in the middle of the compact launch pad. */
public final class CompactLauncherCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<CompactLauncherCoreBlock> CODEC = simpleCodec(CompactLauncherCoreBlock::new);

    public CompactLauncherCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CompactLauncherCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return CompactLauncherBlock.BLUEPRINT;
    }
}
