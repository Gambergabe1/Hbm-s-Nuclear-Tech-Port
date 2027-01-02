package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.TurretBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Where a turret points and what it does.
 *
 * @param loaded  how many shots are in its magazine
 * @param engaged whether it has a target
 * @param fired   whether it has fired this tick
 */
public record TurretStatePayload(BlockPos pos, float yaw, float pitch, int loaded, boolean engaged, boolean fired) implements CustomPacketPayload {
    public static final Type<TurretStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "turret_state"));
    public static final StreamCodec<FriendlyByteBuf, TurretStatePayload> STREAM_CODEC = StreamCodec.ofMember(TurretStatePayload::write, TurretStatePayload::read);

    private static TurretStatePayload read(FriendlyByteBuf buffer) {
        return new TurretStatePayload(buffer.readBlockPos(), buffer.readFloat(), buffer.readFloat(), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean());
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeFloat(yaw);
        buffer.writeFloat(pitch);
        buffer.writeVarInt(loaded);
        buffer.writeBoolean(engaged);
        buffer.writeBoolean(fired);
    }

    @Override
    public Type<TurretStatePayload> type() {
        return TYPE;
    }

    public static void handle(TurretStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().isLoaded(payload.pos) && context.player().level().getBlockEntity(payload.pos) instanceof TurretBlockEntity turret) {
                turret.receiveState(payload);
            }
        });
    }
}
