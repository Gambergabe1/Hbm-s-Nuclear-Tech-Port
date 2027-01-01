package com.hbm.radiation;

import com.hbm.HbmNuclearTech;
import com.hbm.config.RadiationConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;

/** How contaminated every chunk of a level is, in RAD/s. It spreads to the neighbouring chunks and fades over time. */
public final class ChunkRadiation extends SavedData {
    private static final String ID = HbmNuclearTech.MODID + "_radiation";
    private static final SavedData.Factory<ChunkRadiation> FACTORY = new SavedData.Factory<>(ChunkRadiation::new, ChunkRadiation::load);

    private static final int UPDATE_INTERVAL = 20;
    private static final float DECAY = 0.999F;
    private static final float DRAIN = 0.05F;
    private static final float STAYS = 0.6F;
    private static final float TO_SIDE = 0.075F;
    private static final float TO_CORNER = 0.025F;
    /** From here on the surface itself changes. */
    private static final float WASTE_THRESHOLD = 5.0F;

    private Long2FloatOpenHashMap chunks = new Long2FloatOpenHashMap();
    private long[] contaminated = new long[0];

    public static ChunkRadiation get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, ID);
    }

    /** What a place gives off; always zero on the client, which does not know. */
    public static float at(Level level, BlockPos pos) {
        return level instanceof ServerLevel server ? get(server).get(pos) : 0.0F;
    }

    /** Adds radiation unless the chunk already has as much as the source can give. */
    public static void increase(ServerLevel level, BlockPos pos, float amount, float limit) {
        ChunkRadiation radiation = get(level);
        float current = radiation.get(pos);
        if (current < limit) {
            radiation.set(pos, current + amount);
        }
    }

    public static void decrease(ServerLevel level, BlockPos pos, float amount) {
        ChunkRadiation radiation = get(level);
        float current = radiation.get(pos);
        if (current > 0.0F) {
            radiation.set(pos, current - amount);
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && RadiationConfig.chunkRadiationEnabled()) {
            get(level).tick(level);
        }
    }

    public float get(BlockPos pos) {
        return chunks.get(key(pos));
    }

    public void set(BlockPos pos, float amount) {
        long key = key(pos);
        if (amount > 0.0F) {
            chunks.put(key, amount);
        } else {
            chunks.remove(key);
        }
        setDirty();
    }

    public void clear() {
        chunks.clear();
        contaminated = new long[0];
        setDirty();
    }

    private static long key(BlockPos pos) {
        return ChunkPos.asLong(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    private void tick(ServerLevel level) {
        if (level.getGameTime() % UPDATE_INTERVAL == 0 && !chunks.isEmpty()) {
            spread();
            contaminated = chunks.long2FloatEntrySet().stream()
                .filter(entry -> entry.getFloatValue() >= WASTE_THRESHOLD)
                .mapToLong(Long2FloatMap.Entry::getLongKey)
                .toArray();
            spawnFog(level);
        }
        if (contaminated.length > 0 && RadiationConfig.worldEffectsEnabled()) {
            long key = contaminated[level.random.nextInt(contaminated.length)];
            LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(key), ChunkPos.getZ(key));
            if (chunk != null) {
                wither(level, chunk);
            }
        }
    }

    private void spread() {
        Long2FloatOpenHashMap next = new Long2FloatOpenHashMap(chunks.size() + 16);
        for (Long2FloatMap.Entry entry : chunks.long2FloatEntrySet()) {
            float amount = entry.getFloatValue() * DECAY - DRAIN;
            if (amount <= 0.0F) {
                continue;
            }
            if (amount <= 1.0F) {
                next.addTo(entry.getLongKey(), amount);
                continue;
            }
            int x = ChunkPos.getX(entry.getLongKey());
            int z = ChunkPos.getZ(entry.getLongKey());
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    float share = dx == 0 && dz == 0 ? STAYS : dx == 0 || dz == 0 ? TO_SIDE : TO_CORNER;
                    next.addTo(ChunkPos.asLong(x + dx, z + dz), amount * share);
                }
            }
        }
        chunks = next;
        setDirty();
    }

    private void spawnFog(ServerLevel level) {
        RandomSource random = level.random;
        for (long key : contaminated) {
            if (chunks.get(key) <= RadiationConfig.fogThreshold() || random.nextInt(50) != 0) {
                continue;
            }
            int chunkX = ChunkPos.getX(key);
            int chunkZ = ChunkPos.getZ(key);
            if (!level.hasChunk(chunkX, chunkZ)) {
                continue;
            }
            int x = SectionPos.sectionToBlockCoord(chunkX, random.nextInt(16));
            int z = SectionPos.sectionToBlockCoord(chunkZ, random.nextInt(16));
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + random.nextInt(5);
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, x + 0.5D, y + 0.5D, z + 0.5D, 40, 4.0D, 1.5D, 4.0D, 0.0D);
        }
    }

    /** Turns about a third of the surface into its contaminated form. */
    private static void wither(ServerLevel level, LevelChunk chunk) {
        RandomSource random = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (random.nextInt(3) != 0) {
                    continue;
                }
                int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1 - random.nextInt(2);
                pos.set(chunk.getPos().getBlockX(x), Mth.clamp(y, level.getMinBuildHeight(), level.getMaxBuildHeight() - 1), chunk.getPos().getBlockZ(z));
                BlockState withered = Contamination.wither(chunk.getBlockState(pos), random);
                if (withered != null) {
                    level.setBlock(pos, withered, Contamination.UPDATE_FLAGS);
                }
            }
        }
    }

    private static ChunkRadiation load(CompoundTag tag, HolderLookup.Provider registries) {
        ChunkRadiation radiation = new ChunkRadiation();
        long[] keys = tag.getLongArray("chunks");
        int[] amounts = tag.getIntArray("amounts");
        for (int i = 0; i < Math.min(keys.length, amounts.length); i++) {
            radiation.chunks.put(keys[i], Float.intBitsToFloat(amounts[i]));
        }
        return radiation;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] keys = chunks.keySet().toLongArray();
        int[] amounts = new int[keys.length];
        for (int i = 0; i < keys.length; i++) {
            amounts[i] = Float.floatToRawIntBits(chunks.get(keys[i]));
        }
        tag.putLongArray("chunks", keys);
        tag.putIntArray("amounts", amounts);
        return tag;
    }
}
