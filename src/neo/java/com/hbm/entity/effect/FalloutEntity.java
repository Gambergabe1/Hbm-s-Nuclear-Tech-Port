package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.radiation.Contamination;
import com.hbm.radiation.FalloutZone;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import it.unimi.dsi.fastutil.longs.LongArrayList;

/** Ash that rains down after a nuclear explosion and ruins the land. Overhangs at the crater collapse, and the crater fills up or runs dry. */
public class FalloutEntity extends AbstractExplosionEntity {
    /** How far away from the entity ash rains down; zero for an explosion without fallout. */
    private static final EntityDataAccessor<Integer> ASH_RANGE = SynchedEntityData.defineId(FalloutEntity.class, EntityDataSerializers.INT);
    private static final int MIN_FLOOD_RADIUS = 15;
    private static final int MIN_COLLAPSE_RADIUS = 20;
    private static final int RIM = 4;
    private static final int CHUNKS_AHEAD = 24;
    /** Blocks that withstand this keep fallout from reaching what lies below. */
    private static final float SHELTER_RESISTANCE = 300.0F;
    private static final float COLLAPSE_RESISTANCE = 50.0F;
    private static final float MAX_FLOODED_RESISTANCE = 600000.0F;

    private int range;
    private int craterRadius;
    private boolean fallout;
    private boolean flood;
    private int nextChunk;
    private FalloutZone zone;
    private LongArrayList chunks;

    public FalloutEntity(EntityType<? extends FalloutEntity> type, Level level) {
        super(type, level);
    }

    /** @param fallout if false, only the crater itself is taken care of */
    static FalloutEntity create(ServerLevel level, Vec3 pos, int range, int craterRadius, boolean fallout, boolean flood) {
        FalloutEntity entity = new FalloutEntity(HbmEntityTypes.FALLOUT.get(), level);
        entity.setPos(pos);
        entity.fallout = fallout && range > 0;
        entity.craterRadius = craterRadius > MIN_FLOOD_RADIUS ? craterRadius : 0;
        entity.range = entity.fallout ? Math.max(range, entity.craterRadius + RIM) : entity.craterRadius + RIM;
        entity.flood = flood;
        entity.showAsh();
        return entity;
    }

    private void showAsh() {
        entityData.set(ASH_RANGE, fallout ? range : 0);
    }

    public int ashRange() {
        return entityData.get(ASH_RANGE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ASH_RANGE, 0);
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (chunks == null) {
            chunks = chunksInRange();
            zone = FalloutZone.surface(range, random);
        }
        if (tickCount % 20 == 1) {
            for (int i = nextChunk; i < Math.min(chunks.size(), nextChunk + CHUNKS_AHEAD); i++) {
                request(level, new ChunkPos(chunks.getLong(i)));
            }
        }
        long deadline = System.currentTimeMillis() + BombConfig.falloutTime();
        while (nextChunk < chunks.size()) {
            ChunkPos chunk = new ChunkPos(chunks.getLong(nextChunk));
            if (loaded(level, chunk) == null) {
                request(level, chunk);
                return;
            }
            ruin(level, chunk);
            nextChunk++;
            if (nextChunk + CHUNKS_AHEAD <= chunks.size()) {
                request(level, new ChunkPos(chunks.getLong(nextChunk + CHUNKS_AHEAD - 1)));
            }
            if (System.currentTimeMillis() > deadline) {
                return;
            }
        }
        discard();
    }

    /** Nearest first. */
    private LongArrayList chunksInRange() {
        LongArrayList result = new LongArrayList();
        ChunkPos center = chunkPosition();
        int reach = SectionPos.blockToSectionCoord(range) + 1;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                ChunkPos pos = new ChunkPos(center.x + x, center.z + z);
                double dx = Math.max(0.0D, Math.max(pos.getMinBlockX() - getX(), getX() - pos.getMaxBlockX()));
                double dz = Math.max(0.0D, Math.max(pos.getMinBlockZ() - getZ(), getZ() - pos.getMaxBlockZ()));
                if (dx * dx + dz * dz <= (double) range * range) {
                    result.add(pos.toLong());
                }
            }
        }
        result.sort((a, b) -> Integer.compare(center.distanceSquared(a), center.distanceSquared(b)));
        return result;
    }

    private void ruin(ServerLevel level, ChunkPos chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                double distance = Math.hypot(x + 0.5D - getX(), z + 0.5D - getZ());
                if (distance > range) {
                    continue;
                }
                pos.set(x, 0, z);
                if (fallout && zone.hits(distance)) {
                    ruinColumn(level, pos, distance);
                }
                if (distance < craterRadius) {
                    if (craterRadius > MIN_COLLAPSE_RADIUS) {
                        collapse(level, pos);
                    }
                    if (flood) {
                        flood(level, pos);
                    } else {
                        drain(level, pos);
                    }
                }
                if (craterRadius > 0 && Math.abs(distance - craterRadius) < RIM) {
                    wakeFluids(level, pos);
                }
            }
        }
    }

    private static int top(ServerLevel level, BlockPos pos) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1;
    }

    private void ruinColumn(ServerLevel level, BlockPos.MutableBlockPos pos, double distance) {
        int maxDepth = zone.severity(distance);
        int depth = 0;
        boolean inStone = false;
        int top = top(level, pos);
        for (int y = top; y >= level.getMinBuildHeight(); y--) {
            pos.setY(y);
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.liquid()) {
                continue;
            }
            if (state.is(Blocks.BEDROCK)) {
                return;
            }
            if (inStone) {
                depth++;
            }
            inStone |= state.is(BlockTags.MINEABLE_WITH_PICKAXE) && state.canOcclude();
            if (inStone && depth > maxDepth) {
                return;
            }
            BlockState ruined = zone.convert(state, distance, maxDepth - depth);
            if (ruined != null) {
                level.setBlock(pos, ruined, Contamination.UPDATE_FLAGS);
            }
            if (y == top && zone.dropsAsh(distance)) {
                pos.setY(y + 1);
                if (level.getBlockState(pos).isAir() && HbmBlocks.FALLOUT.get().defaultBlockState().canSurvive(level, pos)) {
                    level.setBlock(pos, zone.ash(distance), Contamination.UPDATE_FLAGS);
                }
            }
            if (state.getBlock().getExplosionResistance() > SHELTER_RESISTANCE) {
                return;
            }
        }
    }

    /** Lets an overhang fall down. */
    private static void collapse(ServerLevel level, BlockPos.MutableBlockPos pos) {
        int top = top(level, pos);
        int floor = top;
        boolean gap = false;
        // Only the topmost gap counts; whatever caves lie below it stay as they are.
        for (int y = top; y >= level.getMinBuildHeight(); y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.canBeReplaced()) {
                gap = true;
                floor = y;
            } else if (gap) {
                break;
            }
        }
        if (!gap) {
            return;
        }
        for (int y = floor; y <= top; y++) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.canBeReplaced()) {
                continue;
            }
            float resistance = state.getBlock().getExplosionResistance();
            if (resistance < COLLAPSE_RESISTANCE && y != floor && !state.hasBlockEntity()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Contamination.UPDATE_FLAGS);
                level.setBlock(pos.setY(floor), state, Contamination.UPDATE_FLAGS);
                floor++;
            } else {
                floor = y + 1;
            }
        }
    }

    private static void flood(ServerLevel level, BlockPos.MutableBlockPos pos) {
        for (int y = level.getSeaLevel() - 1; y > level.getMinBuildHeight(); y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.isAir() || state.is(Blocks.WATER)) {
                if (!state.getFluidState().isSource()) {
                    level.setBlock(pos, Blocks.WATER.defaultBlockState(), Contamination.UPDATE_FLAGS);
                }
            } else if (state.canOcclude() || state.getBlock().getExplosionResistance() > MAX_FLOODED_RESISTANCE) {
                return;
            }
        }
    }

    private static void drain(ServerLevel level, BlockPos.MutableBlockPos pos) {
        for (int y = top(level, pos); y > level.getMinBuildHeight(); y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.is(Blocks.WATER)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Contamination.UPDATE_FLAGS);
            } else if (state.canOcclude()) {
                return;
            }
        }
    }

    /** The crater appeared without block updates, so water and lava next to it do not know yet that they can flow. */
    private static void wakeFluids(ServerLevel level, BlockPos.MutableBlockPos pos) {
        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
        for (int y = top(level, pos); y > level.getMinBuildHeight(); y--) {
            FluidState fluid = level.getFluidState(pos.setY(y));
            if (fluid.isEmpty() || !fluid.is(FluidTags.WATER) && !fluid.is(FluidTags.LAVA)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                neighbor.setWithOffset(pos, direction);
                if (direction != Direction.UP && level.isLoaded(neighbor) && level.getBlockState(neighbor).isAir()) {
                    level.scheduleTick(pos.immutable(), fluid.getType(), fluid.getType().getTickDelay(level));
                    break;
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        range = tag.getInt("range");
        craterRadius = tag.getInt("craterRadius");
        fallout = tag.getBoolean("fallout");
        flood = tag.getBoolean("flood");
        nextChunk = tag.getInt("nextChunk");
        chunks = null;
        showAsh();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("range", range);
        tag.putInt("craterRadius", craterRadius);
        tag.putBoolean("fallout", fallout);
        tag.putBoolean("flood", flood);
        tag.putInt("nextChunk", nextChunk);
    }
}
