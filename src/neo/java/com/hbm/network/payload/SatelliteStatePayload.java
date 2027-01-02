package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.client.state.SatelliteLink;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/** What answers on the frequency of the interface in a player's hand. */
public record SatelliteStatePayload(int frequency, Optional<Holder<Item>> satellite) implements CustomPacketPayload {
    public static final Type<SatelliteStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "satellite_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SatelliteStatePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, SatelliteStatePayload::frequency,
        ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.ITEM)), SatelliteStatePayload::satellite,
        SatelliteStatePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SatelliteStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> SatelliteLink.update(payload));
    }
}
