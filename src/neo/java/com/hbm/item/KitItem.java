package com.hbm.item;

import com.hbm.HbmNuclearTech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/** A box that holds what the loot table {@code hbm:kits/<name>} lists. Its owner puts on the armor if they wear none. */
public class KitItem extends Item {
    public KitItem(Properties properties) {
        super(properties);
    }

    private ResourceKey<LootTable> contents() {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(this);
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "kits/" + id.getPath()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            List<ItemStack> contents = serverLevel.getServer().reloadableRegistries().getLootTable(contents()).getRandomItems(
                new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.THIS_ENTITY, player)
                    .withParameter(LootContextParams.ORIGIN, player.position())
                    .create(LootContextParamSets.GIFT)
            );
            if (contents.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }
            stack.consume(1, player);
            for (ItemStack content : contents) {
                if (content.getItem() instanceof ArmorItem armor && wear(player, armor.getEquipmentSlot(), content)) {
                    continue;
                }
                player.getInventory().placeItemBackInInventory(content);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.PLAYERS, 1.0F, 1.0F);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }
        return InteractionResultHolder.consume(stack);
    }

    private static boolean wear(Player player, EquipmentSlot slot, ItemStack stack) {
        if (!player.getItemBySlot(slot).isEmpty()) {
            return false;
        }
        player.setItemSlot(slot, stack);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.hbm.kit").withStyle(ChatFormatting.GRAY));
    }
}
