package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.client.renderer.effect.BeamRenderer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Someone has fired a beam.
 *
 * @param paths the points it went through; the first path starts at the gun
 */
public record BeamPayload(int shooter, boolean offhand, List<List<Vec3>> paths, int color, float width, int duration) implements CustomPacketPayload {
    public static final Type<BeamPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "beam"));
    public static final StreamCodec<FriendlyByteBuf, BeamPayload> STREAM_CODEC = StreamCodec.ofMember(BeamPayload::write, BeamPayload::read);

    private static BeamPayload read(FriendlyByteBuf buffer) {
        return new BeamPayload(
            buffer.readVarInt(),
            buffer.readBoolean(),
            buffer.readList(path -> path.readList(FriendlyByteBuf::readVec3)),
            buffer.readInt(),
            buffer.readFloat(),
            buffer.readVarInt()
        );
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(shooter);
        buffer.writeBoolean(offhand);
        buffer.writeCollection(paths, (out, path) -> out.writeCollection(path, FriendlyByteBuf::writeVec3));
        buffer.writeInt(color);
        buffer.writeFloat(width);
        buffer.writeVarInt(duration);
    }

    @Override
    public Type<BeamPayload> type() {
        return TYPE;
    }

    public static void handle(BeamPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> BeamRenderer.add(payload));
    }
}
