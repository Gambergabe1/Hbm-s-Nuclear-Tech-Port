package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.TurretMenu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Puts a name on the chip of the turret whose menu is open, or takes it off. */
public record TurretNamePayload(String name, boolean add) implements CustomPacketPayload {
    public static final Type<TurretNamePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "turret_name"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TurretNamePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(256), TurretNamePayload::name,
        ByteBufCodecs.BOOL, TurretNamePayload::add,
        TurretNamePayload::new
    );

    @Override
    public Type<TurretNamePayload> type() {
        return TYPE;
    }

    public static void handle(TurretNamePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof TurretMenu menu && menu.stillValid(context.player())) {
                menu.changeWhitelist(payload.name, payload.add);
            }
        });
    }
}
