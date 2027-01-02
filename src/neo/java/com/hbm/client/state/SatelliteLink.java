package com.hbm.client.state;

import com.hbm.network.payload.SatelliteStatePayload;
import com.hbm.registry.HbmDataMaps;
import com.hbm.satellite.Satellite;

import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/** What the client knows about the satellite that the interface in the player's hand controls. */
public final class SatelliteLink {
    @Nullable
    private static SatelliteStatePayload state;

    private SatelliteLink() {
    }

    public static void update(SatelliteStatePayload payload) {
        state = payload;
    }

    public static void clear() {
        state = null;
    }

    public static int frequency() {
        return Minecraft.getInstance().player == null ? 0 : Satellite.frequency(Minecraft.getInstance().player.getMainHandItem());
    }

    /** Null without a satellite on that frequency. */
    @Nullable
    public static Satellite satellite() {
        return state == null || state.frequency() != frequency() ? null : state.satellite().map(item -> item.getData(HbmDataMaps.SATELLITES)).orElse(null);
    }
}
