package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.item.DesignatorItem;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Coordinates the player typed into the designator in their hand. */
public record DesignatorPayload(MissileTarget target, boolean offHand) implements CustomPacketPayload {
    public static final Type<DesignatorPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "designator"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DesignatorPayload> STREAM_CODEC = StreamCodec.composite(
        MissileTarget.STREAM_CODEC, DesignatorPayload::target,
        ByteBufCodecs.BOOL, DesignatorPayload::offHand,
        DesignatorPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DesignatorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ItemStack stack = context.player().getItemInHand(payload.offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (stack.getItem() instanceof DesignatorItem designator && designator.kind() == DesignatorItem.Kind.MANUAL) {
                stack.set(HbmDataComponents.MISSILE_TARGET, payload.target);
            }
        });
    }
}
