package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.util.HbmEffectUtil;

import it.unimi.dsi.fastutil.longs.LongArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Turns the landscape into a crater of tektite and basalt with a ring of mountains around a lake of lava. */
public final class SatelliteImpactEntity extends AbstractExplosionEntity {
    /** For how long one sees the wave of dust. */
    public static final int WAVE_DURATION = 500;
    /** The shape of the crater is made for this radius. */
    private static final double NORMAL_RADIUS = 600.0D;
    private static final double INNER_RING = 200.0D;
    private static final double OUTER_RING = 500.0D;
    private static final int CENTER_DEPTH = 81;
    private static final int EDGE_DEPTH = 14;
    private static final int TEKTITE_DEPTH = 12;
    private static final int ORE_CHANCE = 499;
    private static final int CHUNKS_AHEAD = 64;
    private static final int THUNDER_INTERVAL = 10;
    private static final int EXPLOSION_INTERVAL = 25;
    private static final float VOLUME = 10_000.0F;

    private int radius;
    @Nullable
    private LongArrayList chunks;
    private int nextChunk;

    public SatelliteImpactEntity(EntityType<? extends SatelliteImpactEntity> type, Level level) {
        super(type, level);
    }

    public static void strike(ServerLevel level, Vec3 pos, int radius) {
        SatelliteImpactEntity impact = new SatelliteImpactEntity(HbmEntityTypes.SATELLITE_IMPACT.get(), level);
        impact.setPos(pos);
        impact.radius = radius;
        level.addFreshEntity(impact);
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (chunks == null) {
            chunks = chunksWithin(radius);
        }
        if (nextChunk >= chunks.size()) {
            if (tickCount > WAVE_DURATION) {
                discard();
            }
            return;
        }
        if (tickCount % THUNDER_INTERVAL == 1) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, VOLUME, 0.8F + random.nextFloat() * 0.2F);
        }
        if (tickCount % EXPLOSION_INTERVAL == 1) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, VOLUME, 0.8F + random.nextFloat() * 0.2F);
        }
        float force = (float) radius * radius;
        HbmEffectUtil.radiate(level, position(), radius * 2.0D, 0.0F, force * radius * 0.01F, force * 4.0F, tickCount * HbmEffectUtil.SHOCK_SPEED);
        if (tickCount % 20 == 1) {
            for (int i = nextChunk; i < Math.min(chunks.size(), nextChunk + CHUNKS_AHEAD); i++) {
                request(level, new ChunkPos(chunks.getLong(i)));
            }
        }
        long deadline = System.currentTimeMillis() + BombConfig.blastTime();
        while (nextChunk < chunks.size() && System.currentTimeMillis() < deadline) {
            ChunkPos chunk = new ChunkPos(chunks.getLong(nextChunk));
            if (loaded(level, chunk) == null) {
                request(level, chunk);
                return;
            }
            reshape(level, chunk);
            nextChunk++;
            if (nextChunk + CHUNKS_AHEAD <= chunks.size()) {
                request(level, new ChunkPos(chunks.getLong(nextChunk + CHUNKS_AHEAD - 1)));
            }
        }
    }

    private void reshape(ServerLevel level, ChunkPos chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                double distance = Math.hypot(x + 0.5D - getX(), z + 0.5D - getZ());
                if (distance < radius) {
                    reshapeColumn(level, pos.set(x, 0, z), distance);
                }
            }
        }
    }

    private void reshapeColumn(ServerLevel level, BlockPos.MutableBlockPos pos, double distance) {
        // Where the land is lower than the sea, the crater is as well.
        int surface = Math.min(level.getSeaLevel() - 2, blockPosition().getY());
        double scaled = distance * NORMAL_RADIUS / radius;
        double bowl = -13.0D * Math.exp(-scaled * scaled / 40_000.0D);
        double innerRing = 13.0D * Math.exp(-Math.pow(scaled - INNER_RING, 2.0D) / 400.0D);
        double outerRing = 37.0D * Math.exp(-Math.pow(scaled - OUTER_RING, 2.0D) / 2_000.0D);
        int floor = (int) Math.floor(surface + random.nextInt(2) + bowl + innerRing + outerRing);
        int depth = (int) (CENTER_DEPTH - distance * (CENTER_DEPTH - EDGE_DEPTH) / radius) - random.nextInt(2);
        int bottom = Math.max(level.getMinBuildHeight(), surface - depth);
        int top = Math.max(floor, level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1);
        for (int y = top; y > bottom; y--) {
            BlockState result;
            if (y <= floor) {
                result = floor - y >= TEKTITE_DEPTH ? HbmBlocks.BASALT_SMOOTH.get().defaultBlockState()
                    : (random.nextInt(ORE_CHANCE) == 0 ? HbmBlocks.ORE_TEKTITE_OSMIRIDIUM : HbmBlocks.TEKTITE).get().defaultBlockState();
            } else if (scaled >= OUTER_RING) {
                continue;
            } else {
                result = (y > surface + 1 ? Blocks.AIR : Blocks.LAVA).defaultBlockState();
            }
            BlockState state = level.getBlockState(pos.setY(y));
            if (state != result && state.getDestroySpeed(level, pos) >= 0.0F) {
                level.setBlock(pos, result, Contamination.UPDATE_FLAGS);
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        tickCount = tag.getInt("age");
        radius = tag.getInt("radius");
        nextChunk = tag.getInt("next_chunk");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("age", tickCount);
        tag.putInt("radius", radius);
        tag.putInt("next_chunk", nextChunk);
    }
}
