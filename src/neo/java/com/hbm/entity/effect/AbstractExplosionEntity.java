package com.hbm.entity.effect;

import it.unimi.dsi.fastutil.longs.LongArrayList;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.PushReaction;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/** Part of an explosion that takes many ticks. Nothing moves or harms it, and it keeps the chunks that it works on loaded. */
public abstract class AbstractExplosionEntity extends Entity {
    private static final int TICKET_LIFETIME = 100;
    private static final TicketType<Unit> KEEP_TICKING = TicketType.create("hbm_explosion", (a, b) -> 0, TICKET_LIFETIME);
    private static final TicketType<ChunkPos> LOAD = TicketType.create("hbm_explosion_chunk", Comparator.comparingLong(ChunkPos::toLong), TICKET_LIFETIME);
    /** Enough for the chunk in the middle to tick entities. */
    private static final int TICKING_DISTANCE = 2;

    protected AbstractExplosionEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level) {
            if (tickCount % (TICKET_LIFETIME / 2) == 1) {
                keepTicking(level, chunkPosition());
            }
            tickServer(level);
        }
    }

    protected abstract void tickServer(ServerLevel level);

    protected static void keepTicking(ServerLevel level, ChunkPos pos) {
        level.getChunkSource().addRegionTicket(KEEP_TICKING, pos, TICKING_DISTANCE, Unit.INSTANCE);
    }

    /** All chunks that a circle around this touches, nearest first. */
    protected final LongArrayList chunksWithin(int range) {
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

    /** Loads a chunk in the background, or keeps it loaded; it may not even have been generated yet. */
    protected static void request(ServerLevel level, ChunkPos pos) {
        level.getChunkSource().addRegionTicket(LOAD, pos, 0, pos);
    }

    /** Null while the chunk is still being loaded. */
    @Nullable
    protected static LevelChunk loaded(ServerLevel level, ChunkPos pos) {
        return level.getChunkSource().getChunkNow(pos.x, pos.z);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}
