package com.hbm.item;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Metal that was scraped out of a foundry block, in any amount. */
public final class ScrapsItem extends Item {
    public ScrapsItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(Metal metal) {
        ItemStack stack = new ItemStack(HbmItems.SCRAPS.get());
        stack.set(HbmDataComponents.METAL.get(), metal);
        return stack;
    }

    public static ItemStack create(Holder<FoundryMaterial> material, int amount) {
        return create(new Metal(material, amount));
    }

    @Nullable
    public static Metal contents(ItemStack stack) {
        return stack.getItem() instanceof ScrapsItem ? stack.get(HbmDataComponents.METAL.get()) : null;
    }

    /** The first layer of the model has the shadows, the second the highlights. */
    public static int color(ItemStack stack, int layer) {
        Metal metal = contents(stack);
        if (metal == null) {
            return -1;
        }
        FoundryMaterial material = metal.material().value();
        return 0xFF000000 | (layer == 0 ? material.darkColor() : material.lightColor());
    }

    @Override
    public Component getName(ItemStack stack) {
        Metal metal = contents(stack);
        return Component.translatable(getDescriptionId(), metal == null ? "" : metal.material().value().name());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Metal metal = contents(stack);
        if (metal != null) {
            tooltip.add(metal.describe(flag.hasShiftDown()).withStyle(ChatFormatting.YELLOW));
            if (!metal.material().value().castable()) {
                tooltip.add(Component.translatable("desc.item.scraps.additive").withStyle(ChatFormatting.DARK_RED));
            }
        }
    }
}
