package com.hbm.network.payload;

import com.hbm.HbmNuclearTech;
import com.hbm.item.SirenTrackItem;
import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.item.machine.ChemistryTemplateItem;
import com.hbm.item.machine.CrucibleTemplateItem;
import com.hbm.item.machine.TemplateFolderItem;
import com.hbm.machine.PressRecipeRegistry;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.recipe.ChemistryRecipe;
import com.hbm.recipe.CrucibleAlloyingRecipe;
import com.hbm.registry.HbmItems;
import com.hbm.siren.SirenTrack;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Predicate;

/**
 * A pick from the template folder.
 *
 * @param id the assembler, chemistry or crucible recipe, or the stamp item if {@code stamp} is set
 */
public record TemplatePayload(ResourceLocation id, Kind kind) implements CustomPacketPayload {
    public enum Kind {
        STAMP, RECIPE, SIREN_TRACK
    }

    private static final TagKey<Item> IRON_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/iron"));
    public static final Type<TemplatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "template"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TemplatePayload> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, TemplatePayload::id,
        NeoForgeStreamCodecs.enumCodec(Kind.class), TemplatePayload::kind,
        TemplatePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TemplatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!(player.getMainHandItem().getItem() instanceof TemplateFolderItem) && !(player.getOffhandItem().getItem() instanceof TemplateFolderItem)) {
                return;
            }
            if (payload.kind == Kind.STAMP) {
                giveStamp(player, BuiltInRegistries.ITEM.get(payload.id));
                return;
            }
            if (payload.kind == Kind.SIREN_TRACK) {
                player.registryAccess().registryOrThrow(SirenTrack.REGISTRY).getHolder(payload.id).ifPresent(track -> giveTrack(player, track));
                return;
            }
            Recipe<?> recipe = player.level().getRecipeManager().byKey(payload.id).<Recipe<?>>map(RecipeHolder::value).orElse(null);
            if (recipe instanceof AssemblerRecipe) {
                giveTemplate(player, AssemblyTemplateItem.create(payload.id));
            } else if (recipe instanceof ChemistryRecipe) {
                giveTemplate(player, ChemistryTemplateItem.create(payload.id));
            } else if (recipe instanceof CrucibleAlloyingRecipe) {
                giveTemplate(player, CrucibleTemplateItem.create(payload.id));
            }
        });
    }

    private static void giveStamp(Player player, Item stamp) {
        Item blank = PressRecipeRegistry.getBlankStamp(stamp);
        if (blank != Items.AIR && (player.hasInfiniteMaterials() || take(player.getInventory(), stack -> stack.is(blank)))) {
            give(player, new ItemStack(stamp));
        }
    }

    private static void giveTrack(Player player, Holder<SirenTrack> track) {
        Inventory inventory = player.getInventory();
        Predicate<ItemStack> polymer = stack -> stack.is(HbmItems.PLATE_POLYMER);
        Predicate<ItemStack> iron = stack -> stack.is(IRON_PLATES);
        if (player.hasInfiniteMaterials()) {
            give(player, SirenTrackItem.create(track));
        } else if (inventory.contains(polymer) && inventory.contains(iron)) {
            take(inventory, polymer);
            take(inventory, iron);
            give(player, SirenTrackItem.create(track));
        }
    }

    private static void giveTemplate(Player player, ItemStack template) {
        Inventory inventory = player.getInventory();
        Predicate<ItemStack> dye = stack -> stack.is(Tags.Items.DYES);
        if (player.hasInfiniteMaterials()) {
            give(player, template);
        } else if (inventory.contains(new ItemStack(Items.PAPER)) && inventory.contains(dye)) {
            take(inventory, stack -> stack.is(Items.PAPER));
            take(inventory, dye);
            give(player, template);
        }
    }

    private static boolean take(Inventory inventory, Predicate<ItemStack> filter) {
        return inventory.clearOrCountMatchingItems(filter, 1, inventory) > 0;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
