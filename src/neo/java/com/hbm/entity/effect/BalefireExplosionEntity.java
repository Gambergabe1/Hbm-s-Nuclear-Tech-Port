package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

/** A balefire bomb: it eats a shallow crater into the ground from the middle outwards, and leaves molten rock and eternal green fire in it. */
public class BalefireExplosionEntity extends AbstractExplosionEntity {
    private static final float RADS = 2000.0F;
    private static final float FIRE = 100.0F;
    private static final float BLAST = 500.0F;
    private static final float INDESTRUCTIBLE = 2000000.0F;
    private static final int FIRE_CHANCE = 10;
    private static final int THUNDER_RADIUS = 15;
    private static final int UPDATED_BORDER = 2;
    /** The rock below the crater, from the coldest to the hottest. */
    private static final List<DeferredBlock<Block>> MOLTEN = List.of(
        HbmBlocks.BALEONITITE_SLAKED, HbmBlocks.BALEONITITE_0, HbmBlocks.BALEONITITE_1, HbmBlocks.BALEONITITE_2,
        HbmBlocks.BALEONITITE_3, HbmBlocks.BALEONITITE_4, HbmBlocks.BALEONITITE_CORE
    );

    private int radius;
    private int age;
    /** Columns are handled in a square spiral. */
    private int column;

    public BalefireExplosionEntity(EntityType<? extends BalefireExplosionEntity> type, Level level) {
        super(type, level);
    }

    /** Sets off an explosion along with its green mushroom cloud. */
    public static void detonate(ServerLevel level, Vec3 pos, int radius) {
        BalefireExplosionEntity explosion = new BalefireExplosionEntity(HbmEntityTypes.BALEFIRE_EXPLOSION.get(), level);
        explosion.setPos(pos);
        explosion.radius = Math.max(1, radius);
        level.addFreshEntity(explosion);
        MushroomCloudEntity.spawn(level, pos, radius, true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void tickServer(ServerLevel level) {
        age++;
        boolean thunder = radius > THUNDER_RADIUS;
        if (thunder || random.nextInt(5) == 0) {
            level.playSound(null, getX(), getY(), getZ(), thunder ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.AMBIENT, Math.max(2.0F, radius * 0.05F), 0.8F + random.nextFloat() * 0.2F);
        }
        HbmEffectUtil.radiate(level, position(), radius * 2.0D, radius * RADS, radius * FIRE, radius * BLAST, age * HbmEffectUtil.SHOCK_SPEED);
        long deadline = System.currentTimeMillis() + BombConfig.blastTime();
        for (int i = 0; i <= age; i++) {
            if (column >= 4 * radius * radius) {
                discard();
                return;
            }
            if (!burn(level, column)) {
                return;
            }
            column++;
            if (System.currentTimeMillis() > deadline) {
                return;
            }
        }
    }

    /** @return false if the chunk is not there yet */
    private boolean burn(ServerLevel level, int index) {
        int x = spiral(index, true);
        int z = spiral(index, false);
        int inside = (int) (radius - Math.sqrt(x * x + z * z));
        if (inside <= 0) {
            return true;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(getBlockX() + x, 0, getBlockZ() + z);
        ChunkPos chunk = new ChunkPos(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (loaded(level, chunk) == null) {
            request(level, chunk);
            return false;
        }
        int depth = (int) ((10 + radius / 4) * inside / (float) radius + Math.sin(inside * 0.15D + 2.0D) * 2.0D);
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1;
        int bottom = Math.max(top - depth, level.getMinBuildHeight());
        int flags = inside <= UPDATED_BORDER ? Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS : Contamination.UPDATE_FLAGS;
        for (int y = top; y > bottom; y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.is(HbmBlocks.BLOCK_SCHRABIDIUM_CLUSTER) || state.is(HbmBlocks.CMB_BRICK_REINFORCED) || state.getBlock().getExplosionResistance() > INDESTRUCTIBLE) {
                if (random.nextInt(FIRE_CHANCE) == 0) {
                    ignite(level, pos);
                }
                return true;
            }
            if (!state.isAir()) {
                if (state.hasBlockEntity()) {
                    level.removeBlockEntity(pos);
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
            }
        }
        if (random.nextInt(FIRE_CHANCE) == 0) {
            ignite(level, pos.setY(bottom));
        }
        int heat = (MOLTEN.size() - 1) * inside / radius;
        for (int i = 0; i <= heat; i++) {
            if (level.getBlockState(pos.setY(bottom - i)).is(BlockTags.BASE_STONE_OVERWORLD)) {
                level.setBlock(pos, MOLTEN.get(heat - i).get().defaultBlockState(), Contamination.UPDATE_FLAGS);
            }
        }
        return true;
    }

    /** Puts balefire on top of a block, which also turns schrabidium into euphemium. */
    private static void ignite(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(HbmBlocks.BLOCK_SCHRABIDIUM_CLUSTER)) {
            level.setBlockAndUpdate(pos, HbmBlocks.BLOCK_EUPHEMIUM_CLUSTER.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
        }
        BlockState fire = HbmBlocks.BALEFIRE.get().defaultBlockState();
        if (!state.isAir() && level.isEmptyBlock(pos.above()) && fire.canSurvive(level, pos.above())) {
            level.setBlockAndUpdate(pos.above(), fire);
        }
    }

    private static int spiral(int index, boolean alongX) {
        if (index == 0) {
            return 0;
        }
        int shell = (int) ((Math.sqrt(index) + 1.0D) / 2.0D);
        int side = shell * 2;
        int position = index - (side - 1) * (side - 1);
        int leg = position / side;
        int element = position - side * leg - shell + 1;
        return switch (leg) {
            case 0 -> alongX ? shell : element;
            case 1 -> alongX ? -element : shell;
            case 2 -> alongX ? -shell : -element;
            default -> alongX ? element : -shell;
        };
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        radius = Math.max(1, tag.getInt("radius"));
        age = tag.getInt("age");
        column = tag.getInt("column");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("radius", radius);
        tag.putInt("age", age);
        tag.putInt("column", column);
    }
}
