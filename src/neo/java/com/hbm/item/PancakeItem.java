package com.hbm.item;

import com.hbm.registry.HbmTags;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Scrap metal, nails and gem dust. Charges powered armor, and takes iron teeth to eat. */
public class PancakeItem extends LoreItem {
    public PancakeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(HbmTags.IRON_TEETH)) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("item.hbm.pancake.teeth").withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            FusionCoreItem.chargeArmor(player, Integer.MAX_VALUE);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
