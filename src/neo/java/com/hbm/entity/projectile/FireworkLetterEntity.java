package com.hbm.entity.projectile;

import com.hbm.registry.HbmEntityTypes;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Flies up and turns into a large letter. */
public final class FireworkLetterEntity extends Entity {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(FireworkLetterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LETTER = SynchedEntityData.defineId(FireworkLetterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURST = SynchedEntityData.defineId(FireworkLetterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int FLIGHT_TIME = 30;
    private static final int LETTER_TIME = 30;
    private static final double SPEED = 3.0D;

    /** Of the letter. */
    private int age;

    public FireworkLetterEntity(EntityType<? extends FireworkLetterEntity> type, Level level) {
        super(type, level);
    }

    public static void launch(ServerLevel level, Vec3 pos, int color, char letter) {
        FireworkLetterEntity entity = new FireworkLetterEntity(HbmEntityTypes.FIREWORK_LETTER.get(), level);
        entity.setPos(pos);
        entity.entityData.set(COLOR, color);
        entity.entityData.set(LETTER, (int) letter);
        level.addFreshEntity(entity);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public String letter() {
        return Character.toString(entityData.get(LETTER));
    }

    /** From 0 to 1; negative while it is still flying. */
    public float progress(float partialTick) {
        return entityData.get(BURST) ? Math.min(1.0F, (age + partialTick) / LETTER_TIME) : -1.0F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOR, 0xFF0000);
        builder.define(LETTER, 0);
        builder.define(BURST, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (BURST.equals(data) && level() != null && level().isClientSide && entityData.get(BURST)) {
            level().createFireworks(getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D,
                List.of(new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(color()), IntList.of(), false, false)));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (entityData.get(BURST)) {
            if (++age > LETTER_TIME && !level().isClientSide) {
                discard();
            }
            return;
        }
        move(MoverType.SELF, new Vec3(0.0D, SPEED, 0.0D));
        if (level().isClientSide) {
            level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, getX(), getY(), getZ(), 0.0D, -0.3D, 0.0D);
            level().addAlwaysVisibleParticle(ParticleTypes.SMOKE, true, getX(), getY(), getZ(), 0.0D, -0.2D, 0.0D);
        } else if (tickCount > FLIGHT_TIME) {
            entityData.set(BURST, true);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(COLOR, tag.getInt("color"));
        entityData.set(LETTER, tag.getInt("letter"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("color", color());
        tag.putInt("letter", entityData.get(LETTER));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 65536.0D;
    }
}
