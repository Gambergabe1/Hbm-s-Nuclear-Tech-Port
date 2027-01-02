package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.projectile.DeliveryRocketEntity;
import com.hbm.item.BobmazonCatalogItem;
import com.hbm.recipe.BobmazonOffer;
import com.hbm.registry.HbmTags;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** An order from a catalog. */
public record BobmazonOrderPayload(ResourceLocation offer) implements CustomPacketPayload {
    public static final Type<BobmazonOrderPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "bobmazon_order"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BobmazonOrderPayload> STREAM_CODEC =
        ResourceLocation.STREAM_CODEC.map(BobmazonOrderPayload::new, BobmazonOrderPayload::offer).cast();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BobmazonOrderPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            player.serverLevel().getRecipeManager().byKey(payload.offer).map(RecipeHolder::value)
                .filter(BobmazonOffer.class::isInstance).map(BobmazonOffer.class::cast)
                .filter(offer -> BobmazonCatalogItem.isHolding(player, offer.catalog()))
                .ifPresent(offer -> order(player, offer));
        });
    }

    private static void order(ServerPlayer player, BobmazonOffer offer) {
        if (!player.hasInfiniteMaterials()) {
            if (offer.requirement().isPresent() && !meets(player, offer.requirement().get())) {
                player.sendSystemMessage(Component.translatable("chat.bobmazon.noob"));
                return;
            }
            Inventory inventory = player.getInventory();
            if (inventory.clearOrCountMatchingItems(stack -> stack.is(HbmTags.BOTTLE_CAPS), 0, inventory) < offer.price()) {
                player.sendSystemMessage(Component.translatable("chat.bobmazon.broke"));
                return;
            }
            if (offer.price() > 0) {
                inventory.clearOrCountMatchingItems(stack -> stack.is(HbmTags.BOTTLE_CAPS), offer.price(), inventory);
                player.containerMenu.broadcastChanges();
            }
        }
        DeliveryRocketEntity.sendTo(player, offer.result().copy());
    }

    /** Requires nothing if a data pack has removed the advancement. */
    private static boolean meets(ServerPlayer player, BobmazonOffer.Requirement requirement) {
        AdvancementHolder advancement = player.server.getAdvancements().get(requirement.advancement());
        return advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
