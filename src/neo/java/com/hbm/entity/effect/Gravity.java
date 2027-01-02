package com.hbm.entity.effect;

import com.hbm.registry.HbmDamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** The pull of something very heavy. */
public final class Gravity {
    private static final float SWIRL = 15.0F * Mth.DEG_TO_RAD;
    private static final float DAMAGE = 1000.0F;

    private Gravity() {
    }

    /**
     * Pulls everything close by towards the center. Has to be called on both the client and the server.
     *
     * @param source   what does not pull itself, if it is an entity
     * @param strength how fast something gets within a tick at a distance of one block
     * @param horizon  what comes closer than this is swallowed
     */
    public static void pull(Level level, @Nullable Entity source, Vec3 center, double range, double strength, double horizon, Swallower swallower) {
        for (Entity entity : level.getEntities(source, AABB.ofSize(center, 2.0D * range, 2.0D * range, 2.0D * range))) {
            if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            Vec3 path = center.subtract(entity.position());
            double distance = path.length();
            if (distance > range || distance < 1.0E-4D) {
                continue;
            }
            Vec3 direction = path.normalize();
            if (!(entity instanceof ItemEntity)) {
                direction = direction.yRot(SWIRL);
            }
            // Players move themselves, everything else is moved by the server.
            if (entity instanceof Player player ? player.isLocalPlayer() : !level.isClientSide()) {
                double speed = strength / Math.max(distance * distance, 1.0D);
                entity.setDeltaMovement(entity.getDeltaMovement().add(direction.x * speed, direction.y * speed * 2.0D, direction.z * speed));
            }
            if (level instanceof ServerLevel serverLevel && !(entity instanceof BlackHoleEntity) && distance < horizon && swallower.swallow(serverLevel, entity)) {
                return;
            }
        }
    }

    public static void crush(ServerLevel level, Entity entity, @Nullable Entity source) {
        if (entity instanceof LivingEntity) {
            entity.hurt(new DamageSource(level.damageSources().source(HbmDamageTypes.BLACK_HOLE).typeHolder(), source), DAMAGE);
        } else {
            entity.discard();
        }
    }

    @FunctionalInterface
    public interface Swallower {
        /** Returns whether that was the end of it. */
        boolean swallow(ServerLevel level, Entity entity);
    }
}
