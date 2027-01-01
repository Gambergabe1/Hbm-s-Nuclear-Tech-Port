package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.AnvilMenu;
import com.hbm.recipe.AnvilConstructionRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** A pick from the list of an anvil. */
public record AnvilCraftPayload(ResourceLocation recipe, boolean many) implements CustomPacketPayload {
    private static final int MANY = 64;

    public static final Type<AnvilCraftPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "anvil_craft"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AnvilCraftPayload> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, AnvilCraftPayload::recipe,
        ByteBufCodecs.BOOL, AnvilCraftPayload::many,
        AnvilCraftPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AnvilCraftPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.containerMenu instanceof AnvilMenu menu && menu.stillValid(player)) {
                player.level().getRecipeManager().byKey(payload.recipe).ifPresent(holder -> {
                    if (holder.value() instanceof AnvilConstructionRecipe recipe) {
                        menu.construct(player, recipe, payload.many ? MANY : 1);
                    }
                });
            }
        });
    }
}
