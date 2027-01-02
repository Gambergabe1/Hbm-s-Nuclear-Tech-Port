package com.hbm.item;

import java.util.List;

import com.hbm.airstrike.Airstrike;
import com.hbm.entity.projectile.BomberEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Calls a bomber to where one looks. */
public final class BombCallerItem extends Item {
    private static final double RANGE = 500.0D;

    public BombCallerItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(Holder<Airstrike> airstrike) {
        ItemStack stack = new ItemStack(HbmItems.BOMB_CALLER.get());
        stack.set(HbmDataComponents.AIRSTRIKE, airstrike);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Holder<Airstrike> airstrike = stack.get(HbmDataComponents.AIRSTRIKE);
        HitResult target = player.pick(RANGE, 1.0F, false);
        if (airstrike == null || target.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            BomberEntity.call(serverLevel, airstrike, target.getLocation());
            player.displayClientMessage(Component.translatable("chat.callas"), false);
            level.playSound(null, player.blockPosition(), HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        Holder<Airstrike> airstrike = stack.get(HbmDataComponents.AIRSTRIKE);
        return super.isFoil(stack) || airstrike != null && airstrike.value().glint();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.airstrike").withStyle(ChatFormatting.GRAY));
        Holder<Airstrike> airstrike = stack.get(HbmDataComponents.AIRSTRIKE);
        if (airstrike != null) {
            tooltip.add(Component.translatable("desc.type").append(" ").withStyle(ChatFormatting.GRAY).append(airstrike.value().name()));
        }
    }
}
