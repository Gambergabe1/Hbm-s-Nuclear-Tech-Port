package com.hbm.block;

import com.hbm.machine.StructureBlueprint;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** For the smallest custom missiles. */
public final class CompactLauncherBlock extends CustomLauncherBlock {
    public static final MapCodec<CompactLauncherBlock> CODEC = simpleCodec(CompactLauncherBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 0, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(structure(), HbmBlocks.COMPACT_LAUNCHER, Vec3i.ZERO);

    public CompactLauncherBlock(Properties properties) {
        super(properties);
    }

    private static Map<Vec3i, Supplier<? extends Block>> structure() {
        Map<Vec3i, Supplier<? extends Block>> blocks = new HashMap<>();
        BlockPos.betweenClosedStream(BOUNDS).forEach(pos -> blocks.put(new Vec3i(pos.getX(), pos.getY(), pos.getZ()), HbmBlocks.STRUCT_LAUNCHER));
        blocks.remove(Vec3i.ZERO);
        return blocks;
    }

    @Override
    protected MapCodec<CompactLauncherBlock> codec() {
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
    public int capacity() {
        return 25_000;
    }

    @Override
    public boolean isAdjustable() {
        return false;
    }
}
