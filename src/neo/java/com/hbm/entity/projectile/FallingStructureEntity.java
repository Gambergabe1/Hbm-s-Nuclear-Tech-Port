package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.gun.FallingStructure;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A boxcar, a building or a boat on its way down. */
public class FallingStructureEntity extends Entity {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(FallingStructureEntity.class, EntityDataSerializers.INT);
    private static final double HEIGHT = 50.0D;
    private static final double GRAVITY = 0.03D;
    private static final double TERMINAL_VELOCITY = -1.5D;
    private static final float DAMAGE = 1000.0F;
    /** Heard from far away. */
    private static final float VOLUME = 16.0F;

    public FallingStructureEntity(EntityType<? extends FallingStructureEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** @param target what it lands on */
    public static void drop(ServerLevel level, FallingStructure kind, Vec3 target) {
        release(level, kind, target.add(0.0D, HEIGHT, 0.0D));
    }

    public static void release(ServerLevel level, FallingStructure kind, Vec3 from) {
        FallingStructureEntity structure = new FallingStructureEntity(HbmEntityTypes.FALLING_STRUCTURE.get(), level);
        structure.entityData.set(KIND, kind.ordinal());
        structure.setPos(from);
        level.addFreshEntity(structure);
        level.playSound(null, structure.blockPosition(), kind == FallingStructure.BOXCAR ? HbmSoundEvents.ALARM_TRAINHORN : HbmSoundEvents.WEAPON_BOAT,
            SoundSource.HOSTILE, kind == FallingStructure.BUILDING ? 0.0F : VOLUME, 1.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
    }

    public FallingStructure kind() {
        FallingStructure[] kinds = FallingStructure.values();
        return kinds[Mth.clamp(entityData.get(KIND), 0, kinds.length - 1)];
    }

    @Override
    public void tick() {
        super.tick();
        setPos(position().add(getDeltaMovement()));
        setDeltaMovement(0.0D, Math.max(TERMINAL_VELOCITY, getDeltaMovement().y - GRAVITY), 0.0D);
        if (level() instanceof ServerLevel level) {
            BlockState state = level.getBlockState(blockPosition());
            if (!state.getCollisionShape(level, blockPosition()).isEmpty()) {
                land(level);
                discard();
            } else if (getY() < level.getMinBuildHeight() - 64) {
                discard();
            }
        }
    }

    private void land(ServerLevel level) {
        FallingStructure kind = kind();
        Vec3 pos = position();
        switch (kind) {
            case BOXCAR -> {
                crush(level, new AABB(pos, pos).inflate(2.0D), HbmDamageTypes.BOXCAR);
                shock(level, pos, 24, 1.0D);
                place(level, HbmBlocks.BOXCAR.get().defaultBlockState());
            }
            case BOAT -> {
                crush(level, new AABB(pos, pos).inflate(5.0D, 2.0D, 9.0D), HbmDamageTypes.BOAT);
                for (int offset = -6; offset <= 6; offset += 3) {
                    level.explode(this, pos.x, pos.y, pos.z + offset, 2.0F, Level.ExplosionInteraction.TNT);
                }
                shock(level, pos, 24, 1.0D);
                place(level, HbmBlocks.BOAT.get().defaultBlockState());
            }
            case BUILDING -> {
                ExplosionLarge.spawnParticles(level, pos.x, pos.y + 3.0D, pos.z, 150);
                shock(level, pos, 24, 3.0D);
                crush(level, new AABB(pos, pos).inflate(8.0D), HbmDamageTypes.BUILDING);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BRICKS.defaultBlockState()),
                    pos.x, pos.y + 3.0D, pos.z, 250, 3.0D, 2.0D, 3.0D, 1.0D);
            }
        }
        SoundEvent sound = kind == FallingStructure.BOAT ? HbmSoundEvents.ALARM_GAMBIT : HbmSoundEvents.ENTITY_OLD_EXPLOSION;
        level.playSound(null, blockPosition(), sound, SoundSource.BLOCKS, VOLUME, kind == FallingStructure.BOAT ? 1.0F : 0.5F + random.nextFloat() * 0.1F);
    }

    private static void shock(ServerLevel level, Vec3 pos, int count, double strength) {
        for (int ring = 0; ring < 5; ring++) {
            ExplosionLarge.spawnShock(level, pos.x, pos.y + 1.0D, pos.z, count, strength + ring * 0.5D);
        }
    }

    private void crush(ServerLevel level, AABB area, ResourceKey<DamageType> type) {
        for (Entity entity : level.getEntities(this, area)) {
            entity.hurt(level.damageSources().source(type), DAMAGE);
        }
    }

    private void place(ServerLevel level, BlockState state) {
        BlockPos pos = blockPosition().above();
        if (level.getBlockState(pos).canBeReplaced()) {
            level.setBlockAndUpdate(pos, state);
        }
    }

    /** It falls the same on both sides. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160.0D * 160.0D;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("kind", entityData.get(KIND));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(KIND, tag.getInt("kind"));
    }
}
