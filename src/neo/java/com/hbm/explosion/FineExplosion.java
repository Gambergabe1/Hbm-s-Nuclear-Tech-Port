package com.hbm.explosion;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** An explosion that casts more rays than the 16 to an edge of the vanilla one, whose crater falls apart into strips when the explosion is big. */
public final class FineExplosion extends Explosion {
    private static final float STEP = 0.3F;
    private static final double SEND_RANGE = 250.0D;

    private final ServerLevel level;
    private final Vec3 center;
    private final float strength;
    private final int resolution;

    private FineExplosion(ServerLevel level, Vec3 center, float strength, int resolution) {
        super(level, null, center.x, center.y, center.z, strength, false, BlockInteraction.DESTROY_WITH_DECAY);
        this.level = level;
        this.center = center;
        this.strength = strength;
        this.resolution = resolution;
    }

    public static void detonate(ServerLevel level, Vec3 center, float strength, int resolution) {
        FineExplosion explosion = new FineExplosion(level, center, strength, resolution);
        if (EventHooks.onExplosionStart(level, explosion)) {
            return;
        }
        explosion.explode();
        explosion.finalizeExplosion(false);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) < SEND_RANGE * SEND_RANGE) {
                // the changed blocks reach the client on their own
                player.connection.send(new ClientboundExplodePacket(center.x, center.y, center.z, strength, List.of(), explosion.getHitPlayers().get(player),
                        explosion.getBlockInteraction(), explosion.getSmallExplosionParticles(), explosion.getLargeExplosionParticles(), explosion.getExplosionSound()));
            }
        }
    }

    @Override
    public void explode() {
        // in before the vanilla part, which shows the list to other mods
        getToBlow().addAll(castRays());
        super.explode();
    }

    private Set<BlockPos> castRays() {
        Set<BlockPos> hit = new HashSet<>();
        int last = resolution - 1;
        for (int x = 0; x <= last; x++) {
            for (int y = 0; y <= last; y++) {
                boolean face = x == 0 || x == last || y == 0 || y == last;
                for (int z = 0; z <= last; z += face ? 1 : last) {
                    castRay(new Vec3(x * 2.0D / last - 1.0D, y * 2.0D / last - 1.0D, z * 2.0D / last - 1.0D).normalize().scale(STEP), hit);
                }
            }
        }
        return hit;
    }

    private void castRay(Vec3 step, Set<BlockPos> hit) {
        double x = center.x;
        double y = center.y;
        double z = center.z;
        BlockPos pos = null;
        BlockState state = null;
        float resistance = 0.0F;
        for (float power = strength * (0.7F + level.random.nextFloat() * 0.6F); power > 0.0F; power -= STEP * 0.75F) {
            int blockX = Mth.floor(x);
            int blockY = Mth.floor(y);
            int blockZ = Mth.floor(z);
            if (pos == null || pos.getX() != blockX || pos.getY() != blockY || pos.getZ() != blockZ) {
                pos = new BlockPos(blockX, blockY, blockZ);
                if (!level.isInWorldBounds(pos)) {
                    return;
                }
                state = level.getBlockState(pos);
                FluidState fluid = level.getFluidState(pos);
                Optional<Float> blocked = state.isAir() && fluid.isEmpty() ? Optional.empty()
                        : Optional.of(Math.max(state.getExplosionResistance(level, pos, this), fluid.getExplosionResistance(level, pos, this)));
                resistance = blocked.map(value -> (value + 0.3F) * STEP).orElse(0.0F);
            }
            power -= resistance;
            if (power > 0.0F && !state.isAir()) {
                hit.add(pos);
            }
            x += step.x;
            y += step.y;
            z += step.z;
        }
    }
}
