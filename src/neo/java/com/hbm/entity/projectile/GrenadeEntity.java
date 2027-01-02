package com.hbm.entity.projectile;

import com.hbm.gun.Grenade;
import com.hbm.gun.GrenadeBlast;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/** Any item with an entry in the {@code grenades} data map, thrown. */
public class GrenadeEntity extends ThrowableItemProjectile {
    private static final double GRAVITY = 0.04D;
    private static final double DRAG = 0.98D;
    private static final double SILENT = 0.05D;
    private static final float TUMBLE = 25.0F;

    private int age;

    public GrenadeEntity(EntityType<? extends GrenadeEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GrenadeEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(HbmEntityTypes.ENTITY_GRENADE_GENERIC.get(), owner, level);
        setItem(stack);
    }

    public GrenadeEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(HbmEntityTypes.ENTITY_GRENADE_GENERIC.get(), x, y, z, level);
        setItem(stack);
    }

    /** Null if a data pack has taken away what made it one. */
    @Nullable
    public Grenade grenade() {
        return Grenade.of(getItem());
    }

    public int age() {
        return age;
    }

    @Override
    protected Item getDefaultItem() {
        return HbmItems.GRENADE_GENERIC.get();
    }

    @Override
    public void tick() {
        Grenade grenade = grenade();
        if (grenade == null) {
            discard();
            return;
        }
        Vec3 motion = getDeltaMovement();
        float pitch = getXRot();
        float yaw = getYRot();
        if (isStuck()) {
            baseTick();
        } else if (grenade.bounces()) {
            baseTick();
            roll(grenade);
        } else {
            super.tick();
        }
        xRotO = pitch;
        yRotO = yaw;
        if (motion.lengthSqr() > 1.0E-6D) {
            setXRot(pitch - (float) motion.length() * TUMBLE);
            setYRot(Mth.rotLerp(0.2F, yaw, (float) Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG));
        }
        age++;
        if (level() instanceof ServerLevel level && isAlive()) {
            if (grenade.flare().isPresent()) {
                if (age > grenade.flare().get().duration()) {
                    discard();
                }
            } else if (grenade.fuse().isPresent() && age >= grenade.fuse().get()) {
                goOff(level, grenade);
            } else if (grenade.sputters().isPresent() && age > grenade.sputters().get().after()) {
                GrenadeBlast.scatter(level, this, grenade.sputters().get().fragments(), isOnFire());
            }
        }
    }

    private boolean isStuck() {
        return isNoGravity() && getDeltaMovement().equals(Vec3.ZERO);
    }

    private void roll(Grenade grenade) {
        Vec3 motion = getDeltaMovement().add(0.0D, isNoGravity() ? 0.0D : -GRAVITY, 0.0D);
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        Vec3 after = getDeltaMovement();
        if (horizontalCollision || verticalCollision) {
            boolean alongX = horizontalCollision && after.x != motion.x;
            boolean alongZ = horizontalCollision && after.z != motion.z;
            after = new Vec3(alongX ? -motion.x : motion.x, verticalCollision ? -motion.y : motion.y, alongZ ? -motion.z : motion.z);
            if (!level().isClientSide() && after.length() > SILENT) {
                level().playSound(null, getX(), getY(), getZ(), HbmSoundEvents.WEAPON_G_BOUNCE, SoundSource.HOSTILE, 2.0F, 1.0F);
            }
            after = after.scale(grenade.bounce());
        }
        double friction = onGround() ? level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * DRAG : DRAG;
        setDeltaMovement(after.multiply(friction, DRAG, friction));
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        Grenade grenade = grenade();
        if (grenade == null || grenade.bounces()) {
            return;
        }
        if (grenade.flare().isPresent()) {
            if (result.getType() == HitResult.Type.BLOCK) {
                setPos(result.getLocation());
                setDeltaMovement(Vec3.ZERO);
                setNoGravity(true);
            }
        } else if (level() instanceof ServerLevel level) {
            if (tickCount <= grenade.armingTime()) {
                spawnAtLocation(getItem().copyWithCount(1));
                discard();
            } else {
                goOff(level, grenade);
            }
        }
    }

    private void goOff(ServerLevel level, Grenade grenade) {
        boolean persists = !grenade.bounces() && random.nextFloat() < grenade.persistence();
        if (!persists) {
            discard();
        }
        GrenadeBlast.goOff(level, this, grenade);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        age = tag.getInt("Fuse");
    }
}
