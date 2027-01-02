package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.mojang.serialization.MapCodec;

/** Stands at the bottom of the plasma heater, in the second row from behind. */
public final class PlasmaHeaterCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<PlasmaHeaterCoreBlock> CODEC = simpleCodec(PlasmaHeaterCoreBlock::new);

    public PlasmaHeaterCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<PlasmaHeaterCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return PlasmaHeaterBlock.BLUEPRINT;
    }
}
