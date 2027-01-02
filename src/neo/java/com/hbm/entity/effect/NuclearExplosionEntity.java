package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.entity.mob.GlowingOneEntity;
import com.hbm.entity.mob.ThermonuclearCatEntity;
import com.hbm.explosion.ExplosionNukeRayBatched;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

/**
 * A nuclear explosion: the flash, the shock wave and the crater. Once the crater is there,
 * {@link BuriedFalloutEntity} and {@link FalloutEntity} take care of the land around it.
 */
public class NuclearExplosionEntity extends AbstractExplosionEntity {
    private static final int MAX_FIRE_TICKS = 2400;
    private static final double MAX_RANGE = 1000.0D;
    private static final double SHOCK_RANGE = 160.0D;
    private static final int THUNDER_RADIUS = 30;
    private static final int ADVANCEMENT_RADIUS = 60;
    /** Above this, cats get stronger. */
    private static final int CAT_RADIUS = 120;
    /** How many blocks beyond the crater still lose their footing. */
    private static final int COLLAPSE_MARGIN = 4;
    private static final float SURFACE_FALLOUT_RANGE = 2.5F;

    private int radius;
    private boolean fallout;
    private boolean flood;
    private boolean falloutStarted;
    /** How far the fallout goes if that does not depend on the radius, otherwise 0. */
    private int falloutRadius;
    private CompoundTag savedCrater;
    private ExplosionNukeRayBatched crater;
    private List<ChunkPos> missingChunks;

    public NuclearExplosionEntity(EntityType<? extends NuclearExplosionEntity> type, Level level) {
        super(type, level);
    }

    /** Sets off an explosion along with its mushroom cloud. */
    public static void detonate(ServerLevel level, Vec3 pos, int radius, boolean fallout) {
        detonate(level, pos, radius, fallout, true);
    }

    /** @param falloutRadius in blocks, 0 if there is none */
    public static void detonate(ServerLevel level, Vec3 pos, int radius, int falloutRadius) {
        detonate(level, pos, radius, falloutRadius > 0, falloutRadius, true);
    }

    public static void detonate(ServerLevel level, Vec3 pos, int radius, boolean fallout, boolean mushroomCloud) {
        detonate(level, pos, radius, fallout, 0, mushroomCloud);
    }

    private static void detonate(ServerLevel level, Vec3 pos, int radius, boolean fallout, int falloutRadius, boolean mushroomCloud) {
        NuclearExplosionEntity explosion = new NuclearExplosionEntity(HbmEntityTypes.NUCLEAR_EXPLOSION.get(), level);
        explosion.setPos(pos);
        explosion.radius = Math.max(1, radius);
        explosion.fallout = fallout && BombConfig.falloutEnabled();
        explosion.falloutRadius = falloutRadius;
        explosion.flood = BombConfig.floodCraters() && isWet(level, BlockPos.containing(pos));
        level.addFreshEntity(explosion);
        if (mushroomCloud) {
            MushroomCloudEntity.spawn(level, pos, radius);
        }
    }

    private static boolean isWet(ServerLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_JUNGLE)
            || biome.is(Tags.Biomes.IS_SWAMP) || biome.value().getModifiedClimateSettings().downfall() > 0.85F && biome.value().getPrecipitationAt(pos) != Biome.Precipitation.NONE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (radius <= 0) {
            discard();
            return;
        }
        if (tickCount == 1 && fallout) {
            irradiateCreatures(level);
        }
        if (tickCount < MAX_FIRE_TICKS) {
            radiate(level);
        }
        if (!falloutStarted) {
            float volume = Math.min(1.0F, tickCount / 200.0F);
            boolean thunder = radius > THUNDER_RADIUS;
            level.playSound(
                null, getX(), getY(), getZ(),
                thunder ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.AMBIENT,
                volume * Math.max(2.0F, radius * (thunder ? 0.05F : 0.1F)),
                0.8F + random.nextFloat() * 0.2F
            );
        }
        if (chunksReady(level)) {
            dig(level);
        }
    }

    private void radiate(ServerLevel level) {
        float cubed = (float) Math.pow(radius + 10, 3);
        float rads = 0.0F;
        if (fallout && !falloutStarted) {
            rads = (float) Math.min(1.0E7D, Math.pow(radius, 3) * Math.pow(0.5D, 2.0D * tickCount / radius) + 2.0D * radius);
        }
        float fire = fallout ? 10.0F : (float) (0.5D * cubed * Math.pow(0.5D, 0.5D * tickCount / radius));
        HbmEffectUtil.radiate(level, position(), Math.min(MAX_RANGE, radius * 2.0D), rads, fire, cubed * 0.1F, tickCount * HbmEffectUtil.SHOCK_SPEED);
    }

    private void irradiateCreatures(ServerLevel level) {
        double range = radius * 1.5D;
        for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, new AABB(position(), position()).inflate(range))) {
            if (!(zombie instanceof GlowingOneEntity) && zombie.distanceToSqr(this) < range * range) {
                zombie.convertTo(HbmEntityTypes.ENTITY_GLOWING_ONE.get(), true);
            }
        }
        if (radius > CAT_RADIUS) {
            ThermonuclearCatEntity.convertAround(level, position(), radius);
        }
        if (radius > ADVANCEMENT_RADIUS) {
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(position(), position()).inflate(radius * 2.0D))) {
                HbmAdvancements.award(player, "progress_nuke");
            }
        }
    }

    /** The crater may reach chunks that no player is near. */
    private boolean chunksReady(ServerLevel level) {
        if (falloutStarted) {
            return true;
        }
        if (missingChunks == null || tickCount % 50 == 0) {
            missingChunks = new ArrayList<>();
            ChunkPos center = chunkPosition();
            int reach = SectionPos.blockToSectionCoord(radius) + 1;
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    if (x * x + z * z <= reach * reach) {
                        ChunkPos pos = new ChunkPos(center.x + x, center.z + z);
                        request(level, pos);
                        missingChunks.add(pos);
                    }
                }
            }
        }
        missingChunks.removeIf(pos -> loaded(level, pos) != null);
        return missingChunks.isEmpty();
    }

    private void dig(ServerLevel level) {
        if (falloutStarted) {
            if (tickCount * HbmEffectUtil.SHOCK_SPEED > Math.max(SHOCK_RANGE, radius * 2.0D)) {
                discard();
            }
            return;
        }
        if (crater == null) {
            crater = new ExplosionNukeRayBatched(level, getX(), getY(), getZ(), radius * 2, radius, flood);
            if (savedCrater != null) {
                crater.load(savedCrater);
                savedCrater = null;
            }
        }
        if (!crater.isAusf3Complete) {
            crater.collectTip(BombConfig.blastTime());
        } else if (!crater.perChunk.isEmpty()) {
            crater.processChunk(BombConfig.blastTime());
        } else {
            startFallout(level);
            falloutStarted = true;
        }
    }

    private void startFallout(ServerLevel level) {
        int surfaceRadius = Math.round((falloutRadius > 0 ? falloutRadius : radius * SURFACE_FALLOUT_RANGE) * BombConfig.falloutRange());
        FalloutEntity surface = FalloutEntity.create(level, position(), surfaceRadius, radius + COLLAPSE_MARGIN, fallout && !crater.isContained, flood);
        int depth = Math.round(radius * BombConfig.falloutRange());
        if (fallout && depth > 0) {
            level.addFreshEntity(BuriedFalloutEntity.create(level, position(), depth, surface));
        } else {
            level.addFreshEntity(surface);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        tickCount = tag.getInt("age");
        radius = tag.getInt("radius");
        fallout = tag.getBoolean("fallout");
        falloutRadius = tag.getInt("falloutRadius");
        flood = tag.getBoolean("flood");
        falloutStarted = tag.getBoolean("falloutStarted");
        savedCrater = tag.contains("crater") ? tag.getCompound("crater") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("age", tickCount);
        tag.putInt("radius", radius);
        tag.putBoolean("fallout", fallout);
        tag.putInt("falloutRadius", falloutRadius);
        tag.putBoolean("flood", flood);
        tag.putBoolean("falloutStarted", falloutStarted);
        if (crater != null && !falloutStarted) {
            CompoundTag craterTag = new CompoundTag();
            crater.save(craterTag);
            tag.put("crater", craterTag);
        } else if (savedCrater != null) {
            tag.put("crater", savedCrater);
        }
    }
}
