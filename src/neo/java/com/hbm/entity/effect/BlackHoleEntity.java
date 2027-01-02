package com.hbm.entity.effect;

import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/** Tears the world around it apart and swallows what comes too close. Only a true black hole lasts. */
public class BlackHoleEntity extends Entity {
    public enum Kind implements StringRepresentable {
        SINGULARITY(0xFF8469), COUNTER_RESONANT(0x0065FF), SUPER_HEATED(0xFF5000), RAGING(0xCB00FF), BLACK_HOLE(0xFFB900);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final int color;

        Kind(int color) {
            this.color = color;
        }

        public int color() {
            return color;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(BlackHoleEntity.class, EntityDataSerializers.INT);
    private static final TagKey<Item> COLLAPSING = HbmTags.modItem("collapses_black_holes");

    private static final float SHRINKING = 0.0025F;
    private static final float REACH = 15.0F;
    private static final float PULL_RANGE = 30.0F;
    private static final float PULL = 8.0F;
    private static final float EVENT_HORIZON = 1.5F;
    private static final float SWIRL = 15.0F * Mth.DEG_TO_RAD;
    private static final float INDESTRUCTIBLE = 3_600_000.0F;
    private static final float DAMAGE = 1000.0F;

    public BlackHoleEntity(EntityType<? extends BlackHoleEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static void open(ServerLevel level, Vec3 pos, float size, Kind kind) {
        BlackHoleEntity hole = new BlackHoleEntity(HbmEntityTypes.BLACK_HOLE.get(), level);
        hole.setPos(pos);
        hole.entityData.set(SIZE, size);
        hole.entityData.set(KIND, kind.ordinal());
        level.addFreshEntity(hole);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 0.5F);
        builder.define(KIND, Kind.SINGULARITY.ordinal());
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) {
            if (!shrink(level) || getY() < level.getMinBuildHeight()) {
                discard();
                return;
            }
            swallowBlocks(level);
        }
        pull();
        if (!isRemoved()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.99D));
        }
    }

    /** Returns whether anything is left. */
    private boolean shrink(ServerLevel level) {
        float size = size();
        switch (kind()) {
            case BLACK_HOLE -> {
                return true;
            }
            case RAGING -> {
                size -= Mth.sin(tickCount) * Mth.PI / 20.0F * 0.35F;
                if (random.nextInt(100) == 0) {
                    size -= 0.1F;
                    level.explode(this, getX(), getY(), getZ(), 10.0F, Level.ExplosionInteraction.TNT);
                }
            }
            default -> size -= SHRINKING;
        }
        entityData.set(SIZE, size);
        return size > 0.0F;
    }

    private void swallowBlocks(ServerLevel level) {
        float size = size();
        int reach = Mth.ceil(size * REACH);
        for (int i = 0; i < size * 2.0F; i++) {
            Vec3 direction = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
            for (int step = 0; step < reach; step++) {
                BlockPos pos = BlockPos.containing(position().add(direction.scale(step)));
                if (!level.isLoaded(pos)) {
                    break;
                }
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof LiquidBlock) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                } else if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && state.getBlock().getExplosionResistance() < INDESTRUCTIBLE) {
                    // Becomes rubble, which is gone wherever it lands.
                    FallingBlockEntity.fall(level, pos, state).disableDrop();
                    break;
                }
            }
        }
    }

    private void pull() {
        float size = size();
        double range = size * PULL_RANGE;
        for (Entity entity : level().getEntities(this, getBoundingBox().inflate(range))) {
            if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            Vec3 path = position().subtract(entity.position());
            double distance = path.length();
            if (distance > range || distance < 1.0E-4D) {
                continue;
            }
            Vec3 direction = path.normalize();
            if (!(entity instanceof ItemEntity)) {
                direction = direction.yRot(SWIRL);
            }
            // Players move themselves, everything else is moved by the server.
            if (entity instanceof Player player ? player.isLocalPlayer() : !level().isClientSide()) {
                double strength = size * PULL / Math.max(distance * distance, 1.0D);
                entity.setDeltaMovement(entity.getDeltaMovement().add(direction.x * strength, direction.y * strength * 2.0D, direction.z * strength));
            }
            if (level() instanceof ServerLevel level && !(entity instanceof BlackHoleEntity) && distance < size * EVENT_HORIZON && swallow(level, entity)) {
                return;
            }
        }
    }

    /** Returns whether that was the end of it. */
    private boolean swallow(ServerLevel level, Entity entity) {
        if (entity instanceof ItemEntity item && item.getItem().is(COLLAPSING)) {
            item.discard();
            discard();
            level.explode(this, getX(), getY(), getZ(), 5.0F, true, Level.ExplosionInteraction.TNT);
            return true;
        }
        if (entity instanceof LivingEntity) {
            entity.hurt(new DamageSource(level.damageSources().source(HbmDamageTypes.BLACK_HOLE).typeHolder(), this), DAMAGE);
        } else {
            entity.discard();
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0D * 256.0D;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("size", size());
        tag.putString("kind", kind().getSerializedName());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(SIZE, tag.getFloat("size"));
        for (Kind kind : Kind.values()) {
            if (kind.getSerializedName().equals(tag.getString("kind"))) {
                entityData.set(KIND, kind.ordinal());
            }
        }
    }
}
