package com.hbm.item;

import com.hbm.machine.Wavelength;
import com.hbm.util.LegacyTooltipUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Decides what kind of light a free electron laser makes. */
public class LaserCrystalItem extends Item {
    private final Wavelength wavelength;

    public LaserCrystalItem(Properties properties, Wavelength wavelength) {
        super(properties);
        this.wavelength = wavelength;
    }

    public static Wavelength wavelengthOf(ItemStack stack) {
        return stack.getItem() instanceof LaserCrystalItem crystal ? crystal.wavelength : Wavelength.NONE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (wavelength == Wavelength.DIGAMMA) {
            tooltip.add(Component.literal("THERADIANCEOFATHOUSANDSUNS").withStyle(ChatFormatting.OBFUSCATED));
        } else {
            LegacyTooltipUtil.appendLegacyDescription(this, stack, tooltip);
        }
        tooltip.add(wavelength.description());
    }
}
