package com.hbm.client.sound;

import com.hbm.blockentity.SirenBlockEntity;
import com.hbm.siren.SirenTrack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** What a siren plays, which carries much further than ordinary sounds. */
public final class SirenSound extends AbstractTickableSoundInstance {
    private final SirenBlockEntity siren;
    private final SirenTrack track;

    private SirenSound(SirenBlockEntity siren, SirenTrack track) {
        super(track.sound().value(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.siren = siren;
        this.track = track;
        looping = track.type() == SirenTrack.Type.LOOP;
        attenuation = Attenuation.NONE;
        x = siren.getBlockPos().getX() + 0.5D;
        y = siren.getBlockPos().getY() + 0.5D;
        z = siren.getBlockPos().getZ() + 0.5D;
        volume = currentVolume();
    }

    public static void play(SirenBlockEntity siren, SirenTrack track) {
        Minecraft.getInstance().getSoundManager().play(new SirenSound(siren, track));
    }

    private float currentVolume() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? 0.0F : Mth.clamp(2.0F - 2.0F * (float) Math.sqrt(player.distanceToSqr(x, y, z)) / track.range(), 0.0F, 1.0F);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (siren.sounding() != track) {
            stop();
        } else {
            volume = currentVolume();
        }
    }
}
