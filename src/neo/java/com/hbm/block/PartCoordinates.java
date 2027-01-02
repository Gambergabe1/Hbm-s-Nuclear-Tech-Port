package com.hbm.block;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Where a block sits in a very large machine, counted from the lowest corner of its box. */
public record PartCoordinates(BoundingBox bounds, IntegerProperty x, IntegerProperty y, IntegerProperty z) {
    public static PartCoordinates of(BoundingBox bounds) {
        return new PartCoordinates(
            bounds,
            axis("x", bounds.getXSpan()),
            axis("y", bounds.getYSpan()),
            axis("z", bounds.getZSpan())
        );
    }

    /** A property needs two values at least. */
    private static IntegerProperty axis(String name, int span) {
        return IntegerProperty.create(name, 0, Math.max(span - 1, 1));
    }

    BlockState set(BlockState state, Vec3i offset) {
        return state
            .setValue(x, offset.getX() - bounds.minX())
            .setValue(y, offset.getY() - bounds.minY())
            .setValue(z, offset.getZ() - bounds.minZ());
    }

    Vec3i get(BlockState state) {
        return new Vec3i(state.getValue(x) + bounds.minX(), state.getValue(y) + bounds.minY(), state.getValue(z) + bounds.minZ());
    }
}
