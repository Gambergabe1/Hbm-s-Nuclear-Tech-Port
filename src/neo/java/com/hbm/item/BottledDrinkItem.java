package com.hbm.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.registry.HbmItems;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Capped bottle: needs a bottle opener in either hand, and returns the cap and the empty bottle. */
public class BottledDrinkItem extends LoreItem {
    private static final int POTION_SICKNESS_SECONDS = 5;

    private final float heal;
    private final float rads;
    private final Supplier<? extends Item> emptyBottle;
    private final Supplier<? extends Item> cap;
    private final List<Supplier<MobEffectInstance>> effects;

    public BottledDrinkItem(
        Properties properties,
        float heal,
        float rads,
        Supplier<? extends Item> emptyBottle,
        Supplier<? extends Item> cap,
        List<Supplier<MobEffectInstance>> effects
    ) {
        super(properties);
        this.heal = heal;
        this.rads = rads;
        this.emptyBottle = emptyBottle;
        this.cap = cap;
        this.effects = List.copyOf(effects);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        Item opener = HbmItems.BOTTLE_OPENER.get();
        if (!player.getMainHandItem().is(opener) && !player.getOffhandItem().is(opener)) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide()) {
            return stack;
        }

        HbmEffectUtil.applyPotionSickness(entity, POTION_SICKNESS_SECONDS);
        entity.heal(heal);
        effects.forEach(effect -> entity.addEffect(effect.get(), entity));
        if (rads > 0.0F) {
            // Ingested radiation ignores armor resistance.
            HbmAttachmentAccess.living(entity).increaseRads(rads);
        }

        if (entity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
                give(player, new ItemStack(cap.get()));
                ItemStack bottle = new ItemStack(emptyBottle.get());
                if (stack.isEmpty()) {
                    return bottle;
                }
                give(player, bottle);
            }
        }
        return stack;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
