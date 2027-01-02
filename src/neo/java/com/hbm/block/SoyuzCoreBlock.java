package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.mojang.serialization.MapCodec;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Stands on the ground under the middle of the Soyuz launcher. */
public final class SoyuzCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<SoyuzCoreBlock> CODEC = simpleCodec(SoyuzCoreBlock::new);

    public SoyuzCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SoyuzCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return SoyuzLauncherBlock.BLUEPRINT;
    }

    /** The tower may stand on any side. */
    @Override
    protected List<Direction> facings(BlockState state) {
        return Direction.Plane.HORIZONTAL.stream().toList();
    }
}
