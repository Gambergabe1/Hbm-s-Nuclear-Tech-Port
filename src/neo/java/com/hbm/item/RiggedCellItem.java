package com.hbm.item;

import com.hbm.entity.effect.EnergySphereEntity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;

/** An energy cell that blows up when it is left on the ground for a minute. */
public class RiggedCellItem extends DropReactionItem {
    private static final int RADIUS = 50;
    private static final int FUSE = 60 * 20;
    private static final int LAST_MOMENTS = 100;

    public RiggedCellItem(Properties properties) {
        super(properties, RiggedCellItem::burn);
    }

    private static void burn(ItemEntity item) {
        int left = FUSE - item.tickCount;
        if (item.level() instanceof ServerLevel level) {
            if (left < 0 || item.isOnFire()) {
                item.discard();
                EnergySphereEntity.detonate(level, item.position(), RADIUS, false);
            }
            return;
        }
        spark(item, item.level().random.nextInt(FUSE) >= Math.max(left, 1) ? DustParticleOptions.REDSTONE : ParticleTypes.SMOKE);
        if (left < LAST_MOMENTS) {
            spark(item, ParticleTypes.LAVA);
        }
    }

    private static void spark(ItemEntity item, ParticleOptions particle) {
        RandomSource random = item.level().random;
        item.level().addParticle(
            particle,
            item.getX() + random.nextGaussian() * item.getBbWidth() / 2.0D,
            item.getY() + random.nextDouble() * item.getBbHeight(),
            item.getZ() + random.nextGaussian() * item.getBbWidth() / 2.0D,
            0.0D, 0.0D, 0.0D
        );
    }
}
