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

/** For custom missiles of any size. It has a tower behind the missile. */
public final class LaunchTableBlock extends CustomLauncherBlock {
    public static final MapCodec<LaunchTableBlock> CODEC = simpleCodec(LaunchTableBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-4, 0, -4, 4, 0, 4);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    /** Where the tower stands. */
    private static final int TOWER_Z = 3;
    private static final int TOWER_HEIGHT = 11;

    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(structure(), HbmBlocks.LAUNCH_TABLE, Vec3i.ZERO);

    public LaunchTableBlock(Properties properties) {
        super(properties);
    }

    private static Map<Vec3i, Supplier<? extends Block>> structure() {
        Map<Vec3i, Supplier<? extends Block>> blocks = new HashMap<>();
        BlockPos.betweenClosedStream(BOUNDS).forEach(pos -> blocks.put(new Vec3i(pos.getX(), pos.getY(), pos.getZ()), HbmBlocks.STRUCT_LAUNCHER));
        blocks.remove(Vec3i.ZERO);
        for (int y = 1; y <= TOWER_HEIGHT; y++) {
            blocks.put(new Vec3i(0, y, TOWER_Z), HbmBlocks.STRUCT_SCAFFOLD);
        }
        return blocks;
    }

    @Override
    protected MapCodec<LaunchTableBlock> codec() {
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
        return 100_000;
    }

    @Override
    public boolean isAdjustable() {
        return true;
    }
}
