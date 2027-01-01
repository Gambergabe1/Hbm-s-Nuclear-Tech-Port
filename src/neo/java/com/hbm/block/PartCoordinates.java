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
            IntegerProperty.create("x", 0, bounds.getXSpan() - 1),
            IntegerProperty.create("y", 0, bounds.getYSpan() - 1),
            IntegerProperty.create("z", 0, bounds.getZSpan() - 1)
        );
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
