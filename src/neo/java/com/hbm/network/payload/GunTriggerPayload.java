package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.gun.GunHandler;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A player has pulled or let go of the trigger of a gun. */
public record GunTriggerPayload(boolean secondary, boolean pressed) implements CustomPacketPayload {
    public static final Type<GunTriggerPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "gun_trigger"));
    public static final StreamCodec<ByteBuf, GunTriggerPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, GunTriggerPayload::secondary,
        ByteBufCodecs.BOOL, GunTriggerPayload::pressed,
        GunTriggerPayload::new
    );

    @Override
    public Type<GunTriggerPayload> type() {
        return TYPE;
    }

    public static void handle(GunTriggerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                GunHandler.onTrigger(player, payload.secondary, payload.pressed);
            }
        });
    }
}
