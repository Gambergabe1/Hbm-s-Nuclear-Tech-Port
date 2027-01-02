package com.hbm.item;

import com.hbm.util.HbmEffectUtil;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

/** Never runs out, but takes a while to fill up again. */
public class CanteenItem extends LoreItem {
    private static final int POTION_SICKNESS_SECONDS = 5;

    private final float heal;
    private final List<Supplier<MobEffectInstance>> effects;

    /** The durability of the item is how many seconds it takes until it can be used again. */
    public CanteenItem(Properties properties, float heal, List<Supplier<MobEffectInstance>> effects) {
        super(properties);
        this.heal = heal;
        this.effects = effects;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && stack.getDamageValue() > 0 && level.getGameTime() % 20 == 0) {
            stack.setDamageValue(stack.getDamageValue() - 1);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() > 0 || HbmEffectUtil.hasPotionSickness(player)) {
            return InteractionResultHolder.fail(stack);
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            // The last point would break it.
            stack.setDamageValue(stack.getMaxDamage() - 1);
            entity.heal(heal);
            effects.forEach(effect -> entity.addEffect(effect.get()));
            HbmEffectUtil.applyPotionSickness(entity, POTION_SICKNESS_SECONDS);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 10;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }
}
