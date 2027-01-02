package com.hbm.explosion;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Moves a ball of the world, and everything that lives in it, up into the sky. */
public final class Levitation {
    private static final double CREATURE_MARGIN = 2.0D;

    private Levitation() {
    }

    public static void lift(ServerLevel level, BlockPos center, int radius, int height) {
        liftCreatures(level, center, radius * CREATURE_MARGIN, height);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(pos);
            BlockPos target = pos.above(height);
            // Machines stay where they are, because they are often a part of something larger.
            if (pos.distSqr(center) < radius * radius && !state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && !state.hasBlockEntity() && level.isInWorldBounds(target)) {
                level.setBlock(target, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    private static void liftCreatures(ServerLevel level, BlockPos center, double radius, int height) {
        for (Entity entity : level.getEntities((Entity) null, new AABB(center).inflate(radius), entity -> entity.distanceToSqr(center.getCenter()) <= radius * radius)) {
            if (entity instanceof Sheep) {
                entity.setCustomName(Component.literal("jeb_"));
            } else if (entity instanceof Mob) {
                entity.setCustomName(Component.literal(level.random.nextBoolean() ? "Dinnerbone" : "Grumm"));
            }
            entity.teleportTo(entity.getX(), entity.getY() + height, entity.getZ());
        }
    }
}
