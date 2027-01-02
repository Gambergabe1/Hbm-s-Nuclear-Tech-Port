package com.hbm.gun;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Takes the charges out of an energy gun its holder carries, but leaves it the last one. */
public final class EnergyCellItem extends Item {
    public static final int CAPACITY = 25;

    public EnergyCellItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        int charge = EnergyGunItem.charge(stack);
        if (level.isClientSide() || charge >= CAPACITY || !(holder instanceof Player player)) {
            return;
        }
        for (ItemStack gun : player.getInventory().items) {
            int available = EnergyGunItem.charge(gun);
            if (gun.getItem() instanceof EnergyGunItem && available > 1) {
                EnergyGunItem.setCharge(gun, available - 1);
                EnergyGunItem.setCharge(stack, charge + 1);
                return;
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.gun.charge", EnergyGunItem.charge(stack), CAPACITY).withStyle(ChatFormatting.GREEN));
    }
}
