package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.explosion.Freezing;
import com.hbm.explosion.Scorching;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Freezes or melts the land around it, starting in the middle. */
public class HeatWaveEntity extends AbstractExplosionEntity {
    private static final double CREATURE_MARGIN = 1.25D;
    private static final float BURNING = 10.0F;

    private int radius;
    private boolean cold;
    /** How many columns are done, in the order of a square spiral. */
    private int progress;

    public HeatWaveEntity(EntityType<? extends HeatWaveEntity> type, Level level) {
        super(type, level);
    }

    public static void start(ServerLevel level, Vec3 pos, int radius, boolean cold) {
        HeatWaveEntity wave = new HeatWaveEntity(HbmEntityTypes.HEAT_WAVE.get(), level);
        wave.setPos(pos);
        wave.radius = radius;
        wave.cold = cold;
        level.addFreshEntity(wave);
        wave.strikeCreatures(level);
    }

    private void strikeCreatures(ServerLevel level) {
        double range = radius * CREATURE_MARGIN;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(range), LivingEntity::isAlive)) {
            if (target.distanceToSqr(this) > range * range || target.isSpectator()) {
                continue;
            }
            if (cold) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2400, 4));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1800, 2));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 3600, 2));
                encase(level, target);
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 4));
                target.igniteForSeconds(BURNING);
            }
        }
    }

    private static void encase(ServerLevel level, LivingEntity target) {
        BlockPos.betweenClosedStream(target.getBoundingBox()).forEach(pos -> {
            if (level.isEmptyBlock(pos)) {
                level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void tickServer(ServerLevel level) {
        int size = 2 * radius + 1;
        long deadline = System.nanoTime() + BombConfig.blastTime() * 1_000_000L;
        BlockPos center = blockPosition();
        while (progress < size * size) {
            // Rings around the middle, each of them in rows.
            int ring = Mth.ceil((Math.sqrt(progress + 1) - 1.0D) / 2.0D);
            int step = ring == 0 ? 0 : progress - (2 * ring - 1) * (2 * ring - 1);
            int side = ring == 0 ? 0 : step / (2 * ring);
            int along = ring == 0 ? 0 : step % (2 * ring) - ring;
            int x = side == 0 ? along : side == 1 ? ring : side == 2 ? -along : -ring;
            int z = side == 0 ? -ring : side == 1 ? along : side == 2 ? ring : -along;
            if (cold) {
                Freezing.freezeColumn(level, center, x, z, radius);
            } else {
                Scorching.scorchColumn(level, center, x, z, radius);
            }
            progress++;
            if (System.nanoTime() > deadline) {
                return;
            }
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        radius = tag.getInt("radius");
        cold = tag.getBoolean("cold");
        progress = tag.getInt("progress");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("radius", radius);
        tag.putBoolean("cold", cold);
        tag.putInt("progress", progress);
    }
}
