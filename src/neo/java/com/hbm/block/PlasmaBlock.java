package com.hbm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Burns and holds whoever is in it, and fades after a while. */
public class PlasmaBlock extends Block {
    private static final float BURN_TIME = 10.0F;
    private static final Vec3 SLOWED = new Vec3(0.25D, 0.05D, 0.25D);

    public PlasmaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.igniteForSeconds(BURN_TIME);
        entity.makeStuckInBlock(state, SLOWED);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, net.minecraft.core.Direction side) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, side);
    }
}
