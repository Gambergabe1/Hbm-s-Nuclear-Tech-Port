package com.hbm.item;

import java.util.List;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.hbm.siren.SirenTrack;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/** A cassette for a siren. */
public final class SirenTrackItem extends Item {
    public SirenTrackItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(Holder<SirenTrack> track) {
        ItemStack stack = new ItemStack(HbmItems.SIREN_TRACK.get());
        stack.set(HbmDataComponents.SIREN_TRACK, track);
        return stack;
    }

    @Nullable
    public static SirenTrack getTrack(ItemStack stack) {
        Holder<SirenTrack> track = stack.get(HbmDataComponents.SIREN_TRACK);
        return track == null ? null : track.value();
    }

    public static int color(ItemStack stack, int layer) {
        SirenTrack track = getTrack(stack);
        return layer == 1 && track != null ? FastColor.ARGB32.opaque(track.color().getValue()) : 0xFFFFFFFF;
    }

    @Override
    public Component getName(ItemStack stack) {
        SirenTrack track = getTrack(stack);
        return track == null ? super.getName(stack) : Component.translatable("item.hbm.siren_track.named", super.getName(stack), track.name());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SirenTrack track = getTrack(stack);
        if (track != null) {
            tooltip.add(track.typeText().copy().withStyle(ChatFormatting.GRAY));
            tooltip.add(track.rangeText().copy().withStyle(ChatFormatting.GRAY));
        }
    }
}
