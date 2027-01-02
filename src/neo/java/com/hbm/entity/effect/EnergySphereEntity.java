package com.hbm.entity.effect;

import com.hbm.config.BombConfig;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** A growing ball of energy. Schrabidium erases everything inside; solinium kills what lives and undoes contamination. */
public class EnergySphereEntity extends AbstractExplosionEntity {
    private static final EntityDataAccessor<Integer> RADIUS = SynchedEntityData.defineId(EnergySphereEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(EnergySphereEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLEANSING = SynchedEntityData.defineId(EnergySphereEntity.class, EntityDataSerializers.BOOLEAN);
    private static final float SCHRABIDIUM_RADS = 25000.0F;
    private static final float SCHRABIDIUM_BLAST = 20000.0F;
    private static final float SOLINIUM_RADS = 2500000.0F;
    private static final float INDESTRUCTIBLE = 2000000.0F;

    private int age;
    /** Columns are handled in a square spiral. */
    private int column;

    public EnergySphereEntity(EntityType<? extends EnergySphereEntity> type, Level level) {
        super(type, level);
    }

    /** @param cleansing true for solinium, false for schrabidium */
    public static void detonate(ServerLevel level, Vec3 pos, int radius, boolean cleansing) {
        EnergySphereEntity sphere = new EnergySphereEntity(HbmEntityTypes.ENERGY_SPHERE.get(), level);
        sphere.setPos(pos);
        sphere.entityData.set(RADIUS, radius);
        sphere.entityData.set(CLEANSING, cleansing);
        level.addFreshEntity(sphere);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS, 1);
        builder.define(AGE, 0);
        builder.define(CLEANSING, false);
    }

    /** Whoever comes late sees the sphere as large as everyone else does. */
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (AGE.equals(accessor) && level().isClientSide()) {
            age = entityData.get(AGE);
        }
    }

    public boolean isCleansing() {
        return entityData.get(CLEANSING);
    }

    /** Zero once the sphere has collapsed. */
    public float visibleRadius(float partialTick) {
        return age < entityData.get(RADIUS) ? age + partialTick : 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (level().isClientSide() && age < entityData.get(RADIUS)) {
            level().setSkyFlashTime(2);
        }
    }

    @Override
    protected void tickServer(ServerLevel level) {
        int radius = entityData.get(RADIUS);
        if (age % 20 == 0) {
            entityData.set(AGE, age);
        }
        boolean cleansing = isCleansing();
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.AMBIENT, Math.max(4.0F, radius * 0.1F), 0.8F + random.nextFloat() * 0.2F);
        if (cleansing) {
            HbmEffectUtil.radiate(level, position(), radius, SOLINIUM_RADS, 0.0F);
        } else {
            HbmEffectUtil.radiate(level, position(), radius, SCHRABIDIUM_RADS, 0.0F, radius * SCHRABIDIUM_BLAST, age);
        }
        long deadline = System.currentTimeMillis() + BombConfig.blastTime();
        for (int i = 0; i <= age + 1; i++) {
            if (column >= 4 * radius * radius) {
                if (age >= radius) {
                    discard();
                }
                return;
            }
            if (!sweep(level, column, radius, cleansing)) {
                return;
            }
            column++;
            if (System.currentTimeMillis() > deadline) {
                return;
            }
        }
    }

    /** @return false if the chunk is not there yet */
    private boolean sweep(ServerLevel level, int index, int radius, boolean cleansing) {
        int x = 0;
        int z = 0;
        if (index > 0) {
            int shell = (int) ((Math.sqrt(index) + 1.0D) / 2.0D);
            int side = shell * 2;
            int position = index - (side - 1) * (side - 1);
            int leg = position / side;
            int element = position - side * leg - shell + 1;
            x = leg == 0 ? shell : leg == 1 ? -element : leg == 2 ? -shell : element;
            z = leg == 0 ? element : leg == 1 ? shell : leg == 2 ? -element : -shell;
        }
        int square = radius * radius - x * x - z * z;
        if (square <= 0) {
            return true;
        }
        BlockPos center = blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(center.getX() + x, 0, center.getZ() + z);
        ChunkPos chunk = new ChunkPos(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (loaded(level, chunk) == null) {
            request(level, chunk);
            return false;
        }
        int reach = (int) Math.sqrt(square);
        int top = Math.min(level.getMaxBuildHeight() - 1, center.getY() + reach);
        int bottom = Math.max(level.getMinBuildHeight(), center.getY() - reach + 1);
        for (int y = top; y >= bottom; y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.isAir()) {
                continue;
            }
            BlockState result = cleansing ? cleanse(state, random) : state.getBlock().getExplosionResistance() > INDESTRUCTIBLE ? null : Blocks.AIR.defaultBlockState();
            if (result != null) {
                if (state.hasBlockEntity()) {
                    level.removeBlockEntity(pos);
                }
                boolean border = Mth.square(y - center.getY()) + x * x + z * z > Mth.square(radius - 2);
                level.setBlock(pos, result, border && !cleansing ? Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS : Contamination.UPDATE_FLAGS);
            }
        }
        return true;
    }

    /** Null if solinium leaves the block alone. */
    @Nullable
    static BlockState cleanse(BlockState state, RandomSource random) {
        if (is(state, HbmBlocks.SELLAFIELD_SLAKED.get())) {
            return Blocks.STONE.defaultBlockState();
        } else if (is(state, HbmBlocks.SELLAFIELD_0.get(), HbmBlocks.SELLAFIELD_1.get())) {
            return Blocks.ANDESITE.defaultBlockState();
        } else if (is(state, HbmBlocks.SELLAFIELD_2.get(), HbmBlocks.SELLAFIELD_3.get())) {
            return Blocks.DIORITE.defaultBlockState();
        } else if (is(state, HbmBlocks.SELLAFIELD_4.get(), HbmBlocks.SELLAFIELD_CORE.get())) {
            return Blocks.GRANITE.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SAND.get(), HbmBlocks.WASTE_TRINITITE.get())) {
            return Blocks.SAND.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SAND_RED.get(), HbmBlocks.WASTE_TRINITITE_RED.get())) {
            return Blocks.RED_SAND.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SANDSTONE.get())) {
            return Blocks.SANDSTONE.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SANDSTONE_RED.get())) {
            return Blocks.RED_SANDSTONE.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_TERRACOTTA.get())) {
            return Blocks.TERRACOTTA.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_GRAVEL.get())) {
            return Blocks.GRAVEL.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SNOW.get())) {
            return Blocks.SNOW.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_SNOW_BLOCK.get())) {
            return Blocks.SNOW_BLOCK.defaultBlockState();
        } else if (is(state, HbmBlocks.WASTE_ICE.get())) {
            return Blocks.ICE.defaultBlockState();
        } else if (is(state, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.MYCELIUM, HbmBlocks.WASTE_EARTH.get(), HbmBlocks.WASTE_DIRT.get(), HbmBlocks.WASTE_MYCELIUM.get())) {
            return (random.nextInt(5) < 2 ? Blocks.COARSE_DIRT : Blocks.DIRT).defaultBlockState();
        }
        boolean organic = state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS) || state.is(BlockTags.MINEABLE_WITH_AXE)
            || state.getBlock() instanceof BushBlock || state.is(BlockTags.SWORD_EFFICIENT)
            || is(state, Blocks.CACTUS, Blocks.SPONGE, Blocks.WET_SPONGE, HbmBlocks.FALLOUT.get(), HbmBlocks.WASTE_LEAVES.get());
        return organic ? Blocks.AIR.defaultBlockState() : null;
    }

    private static boolean is(BlockState state, Block... blocks) {
        for (Block block : blocks) {
            if (state.is(block)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(RADIUS, Math.max(1, tag.getInt("radius")));
        entityData.set(CLEANSING, tag.getBoolean("cleansing"));
        age = tag.getInt("age");
        column = tag.getInt("column");
        entityData.set(AGE, age);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("radius", entityData.get(RADIUS));
        tag.putBoolean("cleansing", isCleansing());
        tag.putInt("age", age);
        tag.putInt("column", column);
    }
}
