package com.hbm.api.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A block that reacts to hand tools. */
public interface Toolable {
    enum Tool {
        SCREWDRIVER,
        HAND_DRILL,
        DEFUSER
    }

    /** @return whether the tool did something; called on both the client and the server */
    boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool);
}
