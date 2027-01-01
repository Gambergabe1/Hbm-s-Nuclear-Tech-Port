package com.hbm.item;

import com.hbm.util.FoundryUnits;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Gives molten metal its shape. What comes out is up to the casting recipes. */
public final class MoldItem extends Item {
    private final boolean large;
    private final int capacity;
    private final String shape;
    private final int count;

    /**
     * @param large    whether it needs a full size basin
     * @param capacity how much metal it holds, see {@link FoundryUnits}
     * @param shape    translation key of what it makes
     */
    public MoldItem(Properties properties, boolean large, int capacity, String shape, int count) {
        super(properties);
        this.large = large;
        this.capacity = capacity;
        this.shape = shape;
        this.count = count;
    }

    public boolean isLarge() {
        return large;
    }

    public int capacity() {
        return capacity;
    }

    public Component shapeName() {
        return Component.translatable(shape).append(" x" + count);
    }

    @Override
    public String getDescriptionId() {
        return "item.hbm.mold";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(shapeName().copy().withStyle(ChatFormatting.YELLOW)
            .append(Component.literal(" (").append(FoundryUnits.format(capacity, flag.hasShiftDown())).append(")").withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.translatable(large ? "block.hbm.foundry_basin" : "block.hbm.foundry_mold").withStyle(large ? ChatFormatting.RED : ChatFormatting.GOLD));
    }
}
