package com.hbm.item;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;

/** Hardly anything survives its blade, which is only there as long as it has charges. Dark matter charges it again. */
public class CrucibleItem extends CleavingSwordItem {
    public static final int MAX_CHARGES = 16;
    private static final ItemAttributeModifiers CHARGED = modifiers(500.0D, 1.0D);
    private static final ItemAttributeModifiers DEPLETED = modifiers(5.0D, 0.8D);

    public CrucibleItem(Tier tier, Properties properties) {
        super(tier, properties.attributes(CHARGED));
    }

    private static ItemAttributeModifiers modifiers(double damage, double speed) {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hbm", "crucible"), speed,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
            .build();
    }

    public static int charges(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.CRUCIBLE_CHARGES, MAX_CHARGES);
    }

    public static void setCharges(ItemStack stack, int charges) {
        stack.set(HbmDataComponents.CRUCIBLE_CHARGES, Mth.clamp(charges, 0, MAX_CHARGES));
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return charges(stack) > 0 ? CHARGED : DEPLETED;
    }

    @Override
    protected void afterCleave(ItemStack stack) {
        setCharges(stack, charges(stack) - 1);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        setCharges(stack, charges(stack) - 1);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (!entity.level().isClientSide() && charges(stack) > 0) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), HbmSoundEvents.WEAPON_CRUCIBLE_SWING, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return false;
    }

    @Override
    protected float cleaveDamage(ItemStack stack, Player player) {
        return charges(stack) > 0 ? super.cleaveDamage(stack, player) : 5.0F;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * charges(stack) / MAX_CHARGES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF2020;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.crucible.charge", charges(stack), MAX_CHARGES).withStyle(ChatFormatting.RED));
    }
}
