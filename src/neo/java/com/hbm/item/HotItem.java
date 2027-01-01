package com.hbm.item;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Metal that leaves the furnace glowing, cools down in the inventory and has to be forged while it is hot. */
public class HotItem extends Item {
    private static final float FORGING_HEAT = 0.5F;

    /** Ticks it takes to cool down. */
    private final int maxHeat;

    public HotItem(Properties properties, int maxHeat) {
        super(properties);
        this.maxHeat = maxHeat;
    }

    /** From 0 for cold to 1 for fresh out of the furnace. */
    public static float getHeat(ItemStack stack) {
        return stack.getItem() instanceof HotItem item
            ? Mth.clamp((float) stack.getOrDefault(HbmDataComponents.HEAT, 0) / item.maxHeat, 0.0F, 1.0F)
            : 0.0F;
    }

    public static void setHeat(ItemStack stack, float heat) {
        if (stack.getItem() instanceof HotItem item) {
            setTicks(stack, Math.round(heat * item.maxHeat));
        }
    }

    private static void setTicks(ItemStack stack, int ticks) {
        if (ticks > 0) {
            stack.set(HbmDataComponents.HEAT, ticks);
        } else {
            stack.remove(HbmDataComponents.HEAT);
        }
    }

    /** Anything else can always be worked. */
    public static boolean canForge(ItemStack stack) {
        return !(stack.getItem() instanceof HotItem) || getHeat(stack) >= FORGING_HEAT;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        Integer heat = stack.get(HbmDataComponents.HEAT);
        if (heat != null && !level.isClientSide) {
            setTicks(stack, heat - 1);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Integer forged = stack.get(HbmDataComponents.TIMES_FORGED);
        if (forged != null) {
            tooltip.add(Component.translatable("item.hbm.ingot_steel_dusted.forged", forged));
        }
    }
}
