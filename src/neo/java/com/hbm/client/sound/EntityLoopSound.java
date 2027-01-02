package com.hbm.client.sound;

import com.hbm.entity.mob.HunterChopperEntity;
import com.hbm.entity.projectile.ChopperMineEntity;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.function.BooleanSupplier;

/** Repeats a sound that moves along with an entity. */
public final class EntityLoopSound extends AbstractTickableSoundInstance {
    private static final float VOLUME = 10.0F;

    private final Entity entity;
    private final BooleanSupplier running;
    private final Runnable afterwards;

    private EntityLoopSound(Entity entity, SoundEvent sound, BooleanSupplier running, Runnable afterwards) {
        super(sound, entity.getSoundSource(), SoundInstance.createUnseededRandom());
        this.entity = entity;
        this.running = running;
        this.afterwards = afterwards;
        looping = true;
        volume = VOLUME;
        follow();
    }

    /** Goes on until the entity is gone. */
    public static void play(Entity entity, SoundEvent sound) {
        play(entity, sound, () -> true, () -> {
        });
    }

    private static void play(Entity entity, SoundEvent sound, BooleanSupplier running, Runnable afterwards) {
        Minecraft.getInstance().getSoundManager().play(new EntityLoopSound(entity, sound, running, afterwards));
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof MissileEntity missile) {
            play(missile, HbmSoundEvents.ENTITY_ROCKET_ENGINE);
        } else if (event.getLevel().isClientSide() && event.getEntity() instanceof ChopperMineEntity mine) {
            play(mine, HbmSoundEvents.ENTITY_CHOPPER_MINE_LOOP);
        } else if (event.getLevel().isClientSide() && event.getEntity() instanceof HunterChopperEntity chopper) {
            play(chopper, HbmSoundEvents.ENTITY_CHOPPER_FLYING_LOOP, () -> !chopper.isCrashing(), () -> play(chopper, HbmSoundEvents.ENTITY_CHOPPER_CRASHING_LOOP));
        }
    }

    private void follow() {
        x = entity.getX();
        y = entity.getY();
        z = entity.getZ();
    }

    @Override
    public void tick() {
        if (entity.isRemoved()) {
            stop();
        } else if (!running.getAsBoolean()) {
            stop();
            afterwards.run();
        } else {
            follow();
        }
    }
}
