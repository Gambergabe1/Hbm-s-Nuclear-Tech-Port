package com.hbm.item;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Keeps its wearer alive and wears out quickly. */
public class LifeExtenderItem extends ModularArmorItem {
    public LifeExtenderItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation texture) {
        super(material, Type.CHESTPLATE, properties, texture, texture, null, 0.0F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !(entity instanceof Player player) || player.getItemBySlot(EquipmentSlot.CHEST) != stack) {
            return;
        }
        if (!player.hasEffect(MobEffects.ABSORPTION)) {
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 2, false, true));
        }
        if (level.random.nextInt(3) == 0) {
            stack.hurtAndBreak(1, player, EquipmentSlot.CHEST);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Ouch, that hurts."));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
