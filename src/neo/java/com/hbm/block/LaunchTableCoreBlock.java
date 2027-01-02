package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.mojang.serialization.MapCodec;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Stands in the middle of the large launch pad. */
public final class LaunchTableCoreBlock extends AbstractStructureCoreBlock {
    public static final MapCodec<LaunchTableCoreBlock> CODEC = simpleCodec(LaunchTableCoreBlock::new);

    public LaunchTableCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LaunchTableCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public StructureBlueprint blueprint() {
        return LaunchTableBlock.BLUEPRINT;
    }

    /** The tower may stand on any side. */
    @Override
    protected List<Direction> facings(BlockState state) {
        return Direction.Plane.HORIZONTAL.stream().toList();
    }
}
