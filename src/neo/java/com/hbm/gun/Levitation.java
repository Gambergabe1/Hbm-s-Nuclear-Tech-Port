package com.hbm.gun;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Takes a ball of blocks up into the air, and everyone around it too.
 *
 * @param radius how far away creatures come along, in blocks; the ball itself is smaller
 * @param height how high it goes, in blocks
 */
public record Levitation(int radius, int height) {
    public static final Codec<Levitation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, 48).fieldOf("radius").forGetter(Levitation::radius),
        Codec.intRange(1, 256).fieldOf("height").forGetter(Levitation::height)
    ).apply(instance, Levitation::new));
    /** No block reacts to its neighbors until everything has arrived. */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public void lift(ServerLevel level, BlockPos center) {
        Vec3 middle = Vec3.atCenterOf(center);
        for (Entity entity : level.getEntities((Entity) null, new AABB(center).inflate(radius), entity -> entity.distanceToSqr(middle) < radius * radius)) {
            turn(level, entity);
            entity.teleportRelative(0.0D, height, 0.0D);
        }
        int size = (int) (radius / Math.sqrt(2.0D));
        // from the top down, so that no block lands on one that has yet to move
        for (int y = size; y >= -size; y--) {
            for (int x = -size; x <= size; x++) {
                for (int z = -size; z <= size; z++) {
                    if (2 * (x * x + y * y + z * z) < radius * radius) {
                        move(level, center.offset(x, y, z));
                    }
                }
            }
        }
    }

    private void move(ServerLevel level, BlockPos from) {
        BlockState state = level.getBlockState(from);
        BlockPos to = from.above(height);
        if (state.isAir() || state.getDestroySpeed(level, from) < 0.0F || level.isOutsideBuildHeight(to)) {
            return;
        }
        BlockEntity contents = level.getBlockEntity(from);
        CompoundTag tag = contents == null ? null : contents.saveWithFullMetadata(level.registryAccess());
        if (contents != null) {
            level.removeBlockEntity(from);
        }
        level.setBlock(from, Blocks.AIR.defaultBlockState(), FLAGS);
        level.setBlock(to, state, FLAGS);
        if (tag != null && level.getBlockEntity(to) instanceof BlockEntity moved) {
            moved.loadWithComponents(tag, level.registryAccess());
            moved.setChanged();
        }
    }

    /** The world looks different from up there. */
    private static void turn(ServerLevel level, Entity entity) {
        if (entity instanceof Mob && !entity.hasCustomName()) {
            entity.setCustomName(Component.literal(entity instanceof Sheep ? "jeb_" : level.random.nextBoolean() ? "Dinnerbone" : "Grumm"));
        }
    }
}
