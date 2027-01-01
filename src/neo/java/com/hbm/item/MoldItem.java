package com.hbm.item;

import com.hbm.foundry.FoundryUnits;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Gives molten metal its shape. How much it takes comes from a data map, what comes out from the casting recipes. */
public final class MoldItem extends Item {
    private final String shape;
    private final int count;

    /** @param shape translation key of what it makes */
    public MoldItem(Properties properties, String shape, int count) {
        super(properties);
        this.shape = shape;
        this.count = count;
    }

    /** What a mold makes, for display. */
    public static Component shapeName(ItemStack mold) {
        return mold.getItem() instanceof MoldItem item ? Component.translatable(item.shape).append(" x" + item.count) : mold.getHoverName();
    }

    @Override
    public String getDescriptionId() {
        return "item.hbm.mold";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        HbmDataMaps.Mold mold = HbmDataMaps.mold(stack);
        if (mold != null) {
            tooltip.add(shapeName(stack).copy().withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" (").append(FoundryUnits.format(mold.capacity(), flag.hasShiftDown())).append(")").withStyle(ChatFormatting.GOLD)));
            tooltip.add(mold.large()
                ? Component.translatable("block.hbm.foundry_basin").withStyle(ChatFormatting.RED)
                : Component.translatable("block.hbm.foundry_mold").withStyle(ChatFormatting.GOLD));
        }
    }
}
