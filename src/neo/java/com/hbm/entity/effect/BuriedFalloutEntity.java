package com.hbm.entity.effect;

import com.hbm.block.waste.WasteBlock;
import com.hbm.config.BombConfig;
import com.hbm.radiation.Contamination;
import com.hbm.radiation.FalloutZone;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Contaminates the walls of a crater, including the overhangs that fallout from above does not reach. The surface comes afterwards. */
public class BuriedFalloutEntity extends AbstractExplosionEntity {
    private static final double GOLDEN_ANGLE = Math.PI * (3.0D - Math.sqrt(5.0D));
    private static final int RAYS_PER_TIME_CHECK = 50;

    private int range;
    private int ray;
    private FalloutZone zone;
    private CompoundTag surface = new CompoundTag();

    public BuriedFalloutEntity(EntityType<? extends BuriedFalloutEntity> type, Level level) {
        super(type, level);
    }

    static BuriedFalloutEntity create(ServerLevel level, Vec3 pos, int range, FalloutEntity surface) {
        BuriedFalloutEntity fallout = new BuriedFalloutEntity(HbmEntityTypes.BURIED_FALLOUT.get(), level);
        fallout.setPos(pos);
        fallout.range = range;
        surface.addAdditionalSaveData(fallout.surface);
        return fallout;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (zone == null) {
            zone = FalloutZone.buried(range, random);
        }
        int rays = (int) (Math.PI * range * range);
        long deadline = System.currentTimeMillis() + BombConfig.falloutTime();
        while (ray < rays) {
            double y = 2.0D * ray / Math.max(1, rays - 1) - 1.0D;
            double horizontal = Math.sqrt(1.0D - y * y);
            double angle = GOLDEN_ANGLE * ray;
            cast(level, new Vec3(Math.cos(angle) * horizontal, y, Math.sin(angle) * horizontal));
            if (++ray % RAYS_PER_TIME_CHECK == 0 && System.currentTimeMillis() > deadline) {
                return;
            }
        }
        FalloutEntity next = new FalloutEntity(HbmEntityTypes.FALLOUT.get(), level);
        next.setPos(position());
        next.readAdditionalSaveData(surface);
        level.addFreshEntity(next);
        discard();
    }

    private void cast(ServerLevel level, Vec3 direction) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int distance = 0; distance < range; distance++) {
            pos.set(getX() + direction.x * distance, getY() + direction.y * distance, getZ() + direction.z * distance);
            if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) {
                return;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            BlockState ruined = Contamination.heatSellafite(state, random) != null ? null : zone.convert(state, distance, WasteBlock.MAX_SEVERITY);
            if (ruined != null) {
                level.setBlock(pos, ruined, Contamination.UPDATE_FLAGS);
            }
            if (state.canOcclude() && !state.is(BlockTags.LEAVES)) {
                return;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        range = tag.getInt("range");
        ray = tag.getInt("ray");
        surface = tag.getCompound("surface");
        zone = null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("range", range);
        tag.putInt("ray", ray);
        tag.put("surface", surface);
    }
}
