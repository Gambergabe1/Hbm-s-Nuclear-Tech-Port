package com.hbm.bomb;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** A block that a detonator can set off. */
public interface Detonatable {
    /** @return false if it is not ready to explode */
    boolean detonate(ServerLevel level, BlockPos pos);
}
