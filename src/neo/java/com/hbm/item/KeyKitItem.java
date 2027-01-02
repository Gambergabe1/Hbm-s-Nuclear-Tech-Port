package com.hbm.item;

import java.util.List;
import java.util.Optional;

import com.hbm.lock.BlockLock;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Makes two keys for a lock that one does not have the key of. */
public final class KeyKitItem extends Item {
    private static final int KEYS = 2;

    public KeyKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Optional<BlockLock> lock = BlockLock.of(context.getLevel(), context.getClickedPos());
        if (player == null || lock.isEmpty() || context.getLevel().isClientSide) {
            return InteractionResult.PASS;
        }
        stack.consume(1, player);
        for (int i = 0; i < KEYS; i++) {
            ItemStack key = new ItemStack(HbmItems.KEY_FAKE.get());
            key.set(HbmDataComponents.KEY_PINS, lock.get().pins());
            ItemHandlerHelper.giveItemToPlayer(player, key);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.key_kit.desc").withStyle(ChatFormatting.GRAY));
    }
}
