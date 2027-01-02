package com.hbm.item;

import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.ShortNumber;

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

import java.util.List;

/** Charges the powered armor that its user wears, once. */
public class FusionCoreItem extends Item {
    private final int charge;

    public FusionCoreItem(Properties properties, int charge) {
        super(properties);
        this.charge = charge;
    }

    /** Whether there was anything to charge. */
    public static boolean chargeArmor(Player player, int charge) {
        boolean any = false;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof EnergyItem item && item.getStoredEnergy(armor) < item.getCapacity(armor)) {
                if (!player.level().isClientSide()) {
                    item.setStoredEnergy(armor, (int) Math.min((long) item.getStoredEnergy(armor) + charge, item.getCapacity(armor)));
                }
                any = true;
            }
        }
        return any;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!chargeArmor(player, charge)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_BATTERY, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.fusioncore1", ShortNumber.format(charge)).withStyle(ChatFormatting.YELLOW));
    }
}
