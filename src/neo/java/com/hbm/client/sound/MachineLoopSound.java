package com.hbm.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Repeats a sound at a machine for as long as it runs. */
public final class MachineLoopSound extends AbstractTickableSoundInstance {
    private static final Map<BlockEntity, Map<SoundEvent, MachineLoopSound>> PLAYING = new WeakHashMap<>();
    private static final int TIMEOUT = 5;

    private int idleTicks;

    private MachineLoopSound(BlockEntity machine, SoundEvent sound, float volume) {
        super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        x = machine.getBlockPos().getX() + 0.5D;
        y = machine.getBlockPos().getY() + 0.5D;
        z = machine.getBlockPos().getZ() + 0.5D;
        looping = true;
        this.volume = volume;
    }

    /** Call every client tick of the machine; the sound ends by itself once the calls stop. */
    public static void update(BlockEntity machine, SoundEvent sound, boolean running) {
        update(machine, sound, 1.0F, running);
    }

    public static void update(BlockEntity machine, SoundEvent sound, float volume, boolean running) {
        update(machine, sound, volume, 1.0F, running);
    }

    /** Volume and pitch may change while the sound goes on. */
    public static void update(BlockEntity machine, SoundEvent sound, float volume, float pitch, boolean running) {
        Map<SoundEvent, MachineLoopSound> sounds = PLAYING.computeIfAbsent(machine, key -> new HashMap<>());
        MachineLoopSound playing = sounds.get(sound);
        if (!running) {
            if (playing != null) {
                playing.stop();
                sounds.remove(sound);
            }
            return;
        }
        if (playing == null || playing.isStopped()) {
            playing = new MachineLoopSound(machine, sound, volume);
            sounds.put(sound, playing);
            Minecraft.getInstance().getSoundManager().play(playing);
        }
        playing.volume = volume;
        playing.pitch = pitch;
        playing.idleTicks = 0;
    }

    @Override
    public void tick() {
        if (++idleTicks > TIMEOUT) {
            stop();
        }
    }
}
