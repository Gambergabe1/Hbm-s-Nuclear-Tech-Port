package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.RadarMenu;
import com.hbm.radar.Radar;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** What a radar sees, for a player who looks at its screen. */
public record RadarBlipsPayload(int containerId, BlockPos radar, List<Radar.Blip> blips) implements CustomPacketPayload {
    public static final Type<RadarBlipsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "radar_blips"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RadarBlipsPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, RadarBlipsPayload::containerId,
        BlockPos.STREAM_CODEC, RadarBlipsPayload::radar,
        Radar.Blip.STREAM_CODEC.apply(ByteBufCodecs.list()), RadarBlipsPayload::blips,
        RadarBlipsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RadarBlipsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof RadarMenu menu && menu.containerId == payload.containerId) {
                menu.show(payload.radar, payload.blips);
            }
        });
    }
}
