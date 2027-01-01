package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A number the player typed into the open machine. */
public record MachineSettingPayload(int setting, int value) implements CustomPacketPayload {
    public static final Type<MachineSettingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "machine_setting"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MachineSettingPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, MachineSettingPayload::setting,
        ByteBufCodecs.VAR_INT, MachineSettingPayload::value,
        MachineSettingPayload::new
    );

    /** A menu with such numbers. It has to check them. */
    public interface Receiver {
        void setSetting(int setting, int value);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MachineSettingPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof Receiver menu && context.player().containerMenu.stillValid(context.player())) {
                menu.setSetting(payload.setting, payload.value);
            }
        });
    }
}
