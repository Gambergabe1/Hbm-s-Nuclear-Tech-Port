package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Flies around by itself, has a bar for its health and does not leave until it is dead. */
public abstract class BossMob extends FlyingMob implements Boss, Enemy, IRadiationImmune {
    protected static final double REWARD_RANGE = 200.0D;

    @Nullable
    private final ServerBossEvent bar;

    protected BossMob(EntityType<? extends BossMob> type, Level level, @Nullable BossEvent.BossBarColor color) {
        super(type, level);
        bar = color == null ? null : new ServerBossEvent(getDisplayName(), color, BossEvent.BossBarOverlay.PROGRESS);
        noCulling = true;
        // They turn by themselves.
        lookControl = new LookControl(this) {
            @Override
            public void tick() {
            }
        };
    }

    /** How many times as much damage it takes as its health says, since no attribute goes as high as it needs. */
    protected float resilience() {
        return 1.0F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, amount / resilience());
    }

    @Nullable
    @Override
    public ServerBossEvent bar() {
        return bar;
    }

    /** Turns it to where the path leads. */
    protected void face(Vec3 path) {
        if (path.lengthSqr() > 1.0E-6D) {
            setYRot((float) Math.toDegrees(Math.atan2(-path.x, path.z)));
            setXRot((float) -Math.toDegrees(Math.atan2(path.y, path.horizontalDistance())));
        }
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    /** Also keeps it from counting towards how many monsters there are. */
    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 10.0F;
    }
}
