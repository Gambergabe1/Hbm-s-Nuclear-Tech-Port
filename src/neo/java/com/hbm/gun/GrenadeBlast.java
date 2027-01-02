package com.hbm.gun;

import com.hbm.entity.projectile.BulletEntity;
import com.hbm.entity.projectile.GrenadeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What grenades do when they go off. */
public final class GrenadeBlast {
    private static final float LOOSE_RESISTANCE = 70.0F;
    private static final float BURNING_ARROWS = 50.0F;

    private GrenadeBlast() {
    }

    public static void goOff(ServerLevel level, GrenadeEntity source, Grenade grenade) {
        Vec3 pos = source.position();
        boolean fire = grenade.fire() || source.isOnFire();
        grenade.sound().ifPresent(sound -> level.playSound(
            null, pos.x, pos.y, pos.z, sound, SoundSource.BLOCKS, 4.0F, (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F));
        if (grenade.erases() > 0) {
            erase(level, source, grenade.erases());
        }
        if (grenade.loosens() > 0) {
            loosen(level, source.blockPosition(), grenade.loosens());
        }
        grenade.fragments().forEach(fragments -> scatter(level, source, fragments, fire));
        BulletImpact.apply(level, source, source.getOwner(), grenade.impact(), fire, pos, source.blockPosition());
    }

    public static void scatter(ServerLevel level, GrenadeEntity source, Grenade.Fragments fragments, boolean fire) {
        Vec3 from = source.position().add(0.0D, 0.1D, 0.0D);
        for (int i = 0; i < fragments.count(); i++) {
            Vec3 motion = direction(level.random, source, fragments);
            Projectile fragment = create(level, source, fragments, from, motion);
            if (fragment == null) {
                return;
            }
            if (fire && fragment instanceof AbstractArrow) {
                fragment.igniteForSeconds(BURNING_ARROWS);
            }
            level.addFreshEntity(fragment);
        }
    }

    private static Vec3 direction(RandomSource random, GrenadeEntity source, Grenade.Fragments fragments) {
        Vec3 stray = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(fragments.spread());
        return switch (fragments.direction()) {
            case ANY -> new Vec3(either(random), either(random), either(random)).scale(fragments.speed());
            case UP -> new Vec3(either(random), random.nextDouble(), either(random)).scale(fragments.speed());
            case DOWN -> new Vec3(stray.x, -fragments.speed(), stray.z);
            case ALONG -> source.getDeltaMovement().scale(fragments.speed()).add(stray);
        };
    }

    private static double either(RandomSource random) {
        return random.nextDouble() * 2.0D - 1.0D;
    }

    /** Null if nobody can throw the item. */
    private static Projectile create(ServerLevel level, GrenadeEntity source, Grenade.Fragments fragments, Vec3 from, Vec3 motion) {
        Item item = fragments.item().value();
        ItemStack stack = new ItemStack(item);
        if (Gun.ammunition(item) != null) {
            BulletEntity bullet = new BulletEntity(level, source.getOwner(), item, Items.AIR, false);
            bullet.launch(from, motion);
            return bullet;
        }
        Grenade grenade = Grenade.of(stack);
        if (grenade != null) {
            GrenadeEntity child = new GrenadeEntity(level, from.x, from.y, from.z, stack);
            child.setOwner(source.getOwner());
            child.setDeltaMovement(motion);
            // It has been flying for long enough.
            child.tickCount = grenade.armingTime() + 1;
            return child;
        }
        if (item instanceof ArrowItem arrowItem) {
            Projectile projectile = arrowItem.asProjectile(level, from, stack, net.minecraft.core.Direction.UP);
            projectile.setOwner(source.getOwner());
            projectile.setDeltaMovement(motion);
            if (projectile instanceof AbstractArrow arrow) {
                arrow.setBaseDamage(fragments.damage());
                arrow.setCritArrow(true);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            }
            return projectile;
        }
        return null;
    }

    private static void erase(ServerLevel level, GrenadeEntity source, int reach) {
        BlockPos center = source.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -reach, -reach), center.offset(reach, reach, reach))) {
            if (!level.isEmptyBlock(pos)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        DamageSource cause = level.damageSources().explosion(source, source.getOwner());
        for (Entity target : level.getEntities(source, new AABB(center).inflate(reach))) {
            if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            if (target instanceof LivingEntity living) {
                if (living.isAlive()) {
                    living.setHealth(0.0F);
                    living.die(cause);
                }
            } else {
                target.discard();
            }
        }
    }

    private static void loosen(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(pos);
            if (pos.distSqr(center) <= radius * radius && !state.isAir() && !state.hasBlockEntity() && !(state.getBlock() instanceof LiquidBlock)
                && state.getDestroySpeed(level, pos) >= 0.0F && state.getBlock().getExplosionResistance() <= LOOSE_RESISTANCE) {
                FallingBlockEntity.fall(level, pos.immutable(), state);
            }
        }
    }
}
