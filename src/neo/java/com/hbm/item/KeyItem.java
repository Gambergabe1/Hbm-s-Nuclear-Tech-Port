package com.hbm.item;

import java.util.List;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Something that has a pin configuration. */
public class KeyItem extends Item {
    private final boolean counterfeit;

    /** @param counterfeit whether its pins are there to stay */
    public KeyItem(Properties properties, boolean counterfeit) {
        super(properties);
        this.counterfeit = counterfeit;
    }

    /** @return 0 if it has none */
    public static int getPins(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.KEY_PINS, 0);
    }

    public static boolean canChangePins(ItemStack stack) {
        return stack.getItem() instanceof KeyItem key && !key.counterfeit;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int pins = getPins(stack);
        tooltip.add(pins == 0 ? Component.translatable("desc.keypin2") : Component.translatable("desc.keypin1", pins));
        if (counterfeit) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("desc.keypin3"));
        }
    }
}
