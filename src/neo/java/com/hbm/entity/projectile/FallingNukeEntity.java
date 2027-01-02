package com.hbm.entity.projectile;

import com.hbm.bomb.ModularWarhead;
import com.hbm.registry.HbmEntityTypes;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A modular bomb on its way down. */
public final class FallingNukeEntity extends Entity {
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(FallingNukeEntity.class, EntityDataSerializers.DIRECTION);
    private static final double ACCELERATION = 0.05D;
    private static final double MAX_SPEED = 1.0D;
    private static final float TILT_PER_TICK = 2.0F;
    private static final float MAX_TILT = 76.0F;

    private ModularWarhead warhead = ModularWarhead.EMPTY;

    public FallingNukeEntity(EntityType<? extends FallingNukeEntity> type, Level level) {
        super(type, level);
    }

    public static void drop(ServerLevel level, Vec3 pos, Direction facing, ModularWarhead warhead) {
        FallingNukeEntity bomb = new FallingNukeEntity(HbmEntityTypes.ENTITY_FALLING_NUKE.get(), level);
        bomb.setPos(pos);
        bomb.entityData.set(FACING, facing);
        bomb.warhead = warhead;
        level.addFreshEntity(bomb);
    }

    public Direction facing() {
        return entityData.get(FACING);
    }

    /** How far its nose points down, in degrees. */
    public float tilt(float partialTick) {
        return Math.min(MAX_TILT, (tickCount + partialTick) * TILT_PER_TICK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FACING, Direction.NORTH);
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(0.0D, Math.max(-MAX_SPEED, getDeltaMovement().y - ACCELERATION), 0.0D);
        move(MoverType.SELF, getDeltaMovement());
        if (level() instanceof ServerLevel level && (onGround() || isInWater())) {
            discard();
            warhead.detonate(level, position().add(0.0D, 0.5D, 0.0D));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        warhead = ModularWarhead.load(tag.getCompound("warhead"));
        entityData.set(FACING, Direction.from2DDataValue(tag.getInt("facing")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("warhead", warhead.save());
        tag.putInt("facing", facing().get2DDataValue());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 65536.0D;
    }
}
