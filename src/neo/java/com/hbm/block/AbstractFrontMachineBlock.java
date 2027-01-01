package com.hbm.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;

/** A machine that is placed with its front to the player. */
public abstract class AbstractFrontMachineBlock extends AbstractPoweredMachineBlock {
    protected AbstractFrontMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected final Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }
}
