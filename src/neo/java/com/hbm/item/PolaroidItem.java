package com.hbm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Protects whoever carries it when they are in danger. What it shows is different each time the game starts. */
public class PolaroidItem extends Item {
    private static final float DANGER = 10.0F;
    /** From 1 to 18, but never 4 or 9, which only ever come up if something is wrong. */
    public static final int PICTURE = ThreadLocalRandom.current().ints(1, 19).filter(id -> id != 4 && id != 9).findFirst().orElse(1);

    public PolaroidItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && entity instanceof LivingEntity living && living.getHealth() < DANGER) {
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 2));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.polaroid.chosen").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        for (String line : Component.translatable("item.hbm.polaroid." + PICTURE).getString().split("\\$")) {
            tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }
}
