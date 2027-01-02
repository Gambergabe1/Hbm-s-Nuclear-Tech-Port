package com.hbm.item;

import com.hbm.client.screen.GuideBookScreen;
import com.hbm.guide.GuideBook;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A manual for something complicated. */
public final class GuideBookItem extends Item {
    public GuideBookItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(Holder<GuideBook> book) {
        ItemStack stack = new ItemStack(HbmItems.BOOK_GUIDE_BOOK.get());
        stack.set(HbmDataComponents.GUIDE_BOOK, book);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Holder<GuideBook> book = stack.get(HbmDataComponents.GUIDE_BOOK);
        if (book == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            GuideBookScreen.open(book.value());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Holder<GuideBook> book = stack.get(HbmDataComponents.GUIDE_BOOK);
        if (book != null) {
            tooltip.add(book.value().name().copy().withStyle(ChatFormatting.GRAY));
        }
    }
}
