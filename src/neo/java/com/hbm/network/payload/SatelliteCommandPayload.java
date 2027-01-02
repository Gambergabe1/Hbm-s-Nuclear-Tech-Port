package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.item.SatelliteControllerItem;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.SatelliteCommands;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Coordinates that a player sends to the satellite. Not every satellite cares about the height. */
public record SatelliteCommandPayload(int frequency, int x, int y, int z) implements CustomPacketPayload {
    public static final Type<SatelliteCommandPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "satellite_command"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SatelliteCommandPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, SatelliteCommandPayload::frequency,
        ByteBufCodecs.VAR_INT, SatelliteCommandPayload::x,
        ByteBufCodecs.VAR_INT, SatelliteCommandPayload::y,
        ByteBufCodecs.VAR_INT, SatelliteCommandPayload::z,
        SatelliteCommandPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SatelliteCommandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ItemStack stack = player.getMainHandItem();
                if (stack.getItem() instanceof SatelliteControllerItem controller && Satellite.frequency(stack) == payload.frequency) {
                    SatelliteCommands.execute(player, controller.kind(), payload.frequency, new BlockPos(payload.x, payload.y, payload.z));
                }
            }
        });
    }
}
