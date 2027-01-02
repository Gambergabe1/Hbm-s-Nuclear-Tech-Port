package com.hbm.block;

import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Carries power lines through the air. Only pylons with the same number of wires can be connected to each other. */
public interface PowerPylon {
    /** Where the wires are fixed, relative to the corner of the pylon's block. */
    List<Vec3> mounts(BlockState state);

    /** How far away the next pylon can be. */
    int range();
}
