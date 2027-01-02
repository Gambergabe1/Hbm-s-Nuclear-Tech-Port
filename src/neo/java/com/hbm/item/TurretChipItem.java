package com.hbm.item;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Tells turrets whom to leave alone. Whoever uses it puts their name on it. */
public class TurretChipItem extends Item {
    public TurretChipItem(Properties properties) {
        super(properties.component(HbmDataComponents.TURRET_WHITELIST, List.of()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (String name : stack.getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.<String>of())) {
            tooltip.add(Component.literal(name).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            String name = player.getGameProfile().getName();
            List<String> names = new ArrayList<>(stack.getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of()));
            if (!names.contains(name)) {
                names.add(name);
                stack.set(HbmDataComponents.TURRET_WHITELIST, List.copyOf(names));
            }
            player.displayClientMessage(Component.translatable("chat.addpldata"), true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
