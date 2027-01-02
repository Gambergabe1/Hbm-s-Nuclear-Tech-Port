package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Nothing can harm it, and only peas make it go away. */
public class QuackosEntity extends DuckEntity implements Boss, IRadiationImmune {
    /** How many times as large as a duck it is. */
    public static final float SIZE = 25.0F;
    private static final double RETURN_SPREAD = 30.0D;
    private static final double VIEW_DISTANCE = 512.0D;

    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public QuackosEntity(EntityType<? extends QuackosEntity> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    @Override
    public ServerBossEvent bar() {
        return bar;
    }

    @Override
    protected SoundEvent quack() {
        return HbmSoundEvents.ENTITY_MEGAQUACC;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public void setHealth(float health) {
        if (health >= getHealth()) {
            super.setHealth(health);
        }
    }

    @Override
    public void kill() {
    }

    /** It comes back from the void, somewhere else. */
    @Override
    protected void onBelowWorld() {
        if (!level().isClientSide) {
            setDeltaMovement(0.0D, 0.0D, 0.0D);
            teleportTo(getX() + random.nextGaussian() * RETURN_SPREAD, level().getMaxBuildHeight(), getZ() + random.nextGaussian() * RETURN_SPREAD);
        }
    }

    /** What the peas are for. */
    public void leave(ServerLevel level) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5D), getZ(), 600, getBbWidth() * 0.5D, getBbHeight() * 0.25D, getBbWidth() * 0.5D, 0.05D);
        discard();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = super.mobInteract(player, hand);
        if (result.consumesAction() || isVehicle() || player.isSecondaryUseActive()) {
            return result;
        }
        if (!level().isClientSide) {
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }
}
