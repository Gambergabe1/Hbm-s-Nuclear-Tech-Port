package com.hbm.block;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

/** A 4x4 machine; cables and pipes connect to the two middle blocks on the front and back, at the bottom. */
public abstract class AbstractTemplateMachineBlock extends AbstractPoweredMachineBlock {
    protected AbstractTemplateMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public final boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0
            && (offset.getX() == 0 || offset.getX() == 1)
            && (offset.getZ() == bounds().minZ() || offset.getZ() == bounds().maxZ());
    }
}
