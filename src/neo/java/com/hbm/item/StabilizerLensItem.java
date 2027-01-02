package com.hbm.item;

import com.hbm.darkfusion.StabilizerLens;

import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shows how worn a lens is. It lasts longer than ordinary durability can count. */
public final class StabilizerLensItem extends Item {
    public StabilizerLensItem(Properties properties) {
        super(properties);
    }

    private static float remaining(ItemStack stack) {
        StabilizerLens lens = StabilizerLens.of(stack);
        return lens == null ? 1.0F : Mth.clamp(1.0F - (float) ((double) StabilizerLens.wear(stack) / lens.durability()), 0.0F, 1.0F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return StabilizerLens.wear(stack) > 0L;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * remaining(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(remaining(stack) / 3.0F, 1.0F, 1.0F);
    }
}
