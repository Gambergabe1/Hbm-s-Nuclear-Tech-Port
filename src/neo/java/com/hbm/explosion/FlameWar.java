package com.hbm.explosion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;

/** Lots of explosions all over the place, and everything that can burn burns. */
public final class FlameWar {
    private static final float CENTER_EXPLOSION = 15.0F;
    private static final int EXPLOSIONS = 200;
    private static final float EXPLOSION = 10.0F;
    private static final int EXPLOSION_SPREAD = 75;
    private static final int FIRE_RADIUS = 70;

    private FlameWar() {
    }

    public static void start(ServerLevel level, BlockPos pos) {
        BlockPos center = pos.immutable();
        MinecraftServer server = level.getServer();
        level.explode(null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D, CENTER_EXPLOSION, true, Level.ExplosionInteraction.TNT);
        ignite(level, center);
        for (int i = 0; i < EXPLOSIONS; i++) {
            // Spread over the spare time of the following ticks.
            server.tell(new TickTask(server.getTickCount() + i / 2, () -> explodeSomewhere(level, center)));
        }
    }

    private static void explodeSomewhere(ServerLevel level, BlockPos center) {
        RandomSource random = level.random;
        BlockPos pos = center.offset(
            random.nextIntBetweenInclusive(-EXPLOSION_SPREAD, EXPLOSION_SPREAD),
            random.nextIntBetweenInclusive(-EXPLOSION_SPREAD, EXPLOSION_SPREAD),
            random.nextIntBetweenInclusive(-EXPLOSION_SPREAD, EXPLOSION_SPREAD));
        if (level.isLoaded(pos)) {
            level.explode(null, pos.getX(), pos.getY(), pos.getZ(), EXPLOSION, true, Level.ExplosionInteraction.TNT);
        }
    }

    private static void ignite(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FIRE_RADIUS, -FIRE_RADIUS, -FIRE_RADIUS), center.offset(FIRE_RADIUS, FIRE_RADIUS, FIRE_RADIUS))) {
            if (pos.distSqr(center) < FIRE_RADIUS * FIRE_RADIUS && level.isLoaded(pos) && level.getBlockState(pos).isFlammable(level, pos, Direction.UP) && level.isEmptyBlock(pos.above())) {
                level.setBlock(pos.above(), BaseFireBlock.getState(level, pos.above()), Block.UPDATE_ALL);
            }
        }
    }
}
