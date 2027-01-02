package com.hbm.reactor;

import com.hbm.radiation.Contamination;
import com.hbm.radiation.FalloutZone;
import com.hbm.block.waste.WasteBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** What is left around a nuclear reactor that got too hot. */
public final class Meltdown {
    private static final int RADIUS = 35;
    private static final int RADIUS_SQR = RADIUS * RADIUS / 2;

    private Meltdown() {
    }

    /** Ruins everything around, without regard to what is in between. */
    public static void contaminate(ServerLevel level, BlockPos center) {
        RandomSource random = level.random;
        FalloutZone zone = FalloutZone.surface(RADIUS, random);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            double distanceSqr = pos.distSqr(center);
            if (distanceSqr >= RADIUS_SQR + random.nextInt(RADIUS_SQR / 5) || level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            BlockState ruined = state.isAir() ? null : zone.convert(state, Math.sqrt(distanceSqr), WasteBlock.MAX_SEVERITY);
            if (ruined != null) {
                level.setBlock(pos, ruined, Contamination.UPDATE_FLAGS);
            }
        }
    }
}
