package com.hbm.client.sound;

import com.hbm.entity.projectile.MissileEntity;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Repeats a sound that moves along with an entity. */
public final class EntityLoopSound extends AbstractTickableSoundInstance {
    private static final float VOLUME = 10.0F;

    private final Entity entity;

    private EntityLoopSound(Entity entity, SoundEvent sound) {
        super(sound, entity.getSoundSource(), SoundInstance.createUnseededRandom());
        this.entity = entity;
        looping = true;
        volume = VOLUME;
        follow();
    }

    /** Goes on until the entity is gone. */
    public static void play(Entity entity, SoundEvent sound) {
        Minecraft.getInstance().getSoundManager().play(new EntityLoopSound(entity, sound));
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof MissileEntity missile) {
            play(missile, HbmSoundEvents.ENTITY_ROCKET_ENGINE);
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
        } else {
            follow();
        }
    }
}
