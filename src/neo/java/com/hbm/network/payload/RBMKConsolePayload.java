package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.menu.rbmk.RBMKConsoleMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.BitSet;

/**
 * A button press in the reactor console.
 *
 * @param value     extraction in percent, or the display slot
 * @param selection the selected columns
 */
public record RBMKConsolePayload(BlockPos pos, Action action, int value, BitSet selection) implements CustomPacketPayload {
    public enum Action {
        SET_RODS,
        CYCLE_READING,
        ASSIGN_COLUMNS
    }

    public static final Type<RBMKConsolePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "rbmk_console")
    );

    public static final StreamCodec<FriendlyByteBuf, RBMKConsolePayload> STREAM_CODEC = StreamCodec.of(
        (buffer, payload) -> {
            buffer.writeBlockPos(payload.pos);
            buffer.writeEnum(payload.action);
            buffer.writeVarInt(payload.value);
            buffer.writeFixedBitSet(payload.selection, RBMKConsoleBlockEntity.COLUMNS);
        },
        buffer -> new RBMKConsolePayload(
            buffer.readBlockPos(),
            buffer.readEnum(Action.class),
            buffer.readVarInt(),
            buffer.readFixedBitSet(RBMKConsoleBlockEntity.COLUMNS)
        )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RBMKConsolePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            if (!player.level().isLoaded(payload.pos)
                || !(player.level().getBlockEntity(payload.pos) instanceof RBMKConsoleBlockEntity console)
                || !(player.containerMenu instanceof RBMKConsoleMenu menu)
                || !menu.controls(console)
                || !menu.stillValid(player)) {
                return;
            }
            switch (payload.action) {
                case SET_RODS -> console.setControlRods(payload.selection, payload.value / 100.0D);
                case CYCLE_READING -> console.cycleReading(payload.value);
                case ASSIGN_COLUMNS -> console.assignColumns(payload.value, payload.selection);
            }
        });
    }
}
