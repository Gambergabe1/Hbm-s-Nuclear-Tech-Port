package com.hbm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Coil of the nuclear transmutation device. Its charges are its durability; lightning restores them one by one. */
public class RedcoilCapacitorItem extends Item {
    public static final int CHARGES = 10;

    public RedcoilCapacitorItem(Properties properties) {
        super(properties.durability(CHARGES));
    }

    public static int charges(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null || player.isShiftKeyDown() || !stack.isDamaged()) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            stack.setDamageValue(stack.getDamageValue() - 1);
            BlockPos pos = context.getClickedPos();
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2.5F, true, Level.ExplosionInteraction.BLOCK);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(pos.getBottomCenter());
                level.addFreshEntity(bolt);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** It is an empty capacitor then, not a broken tool. */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int charges = charges(stack);
        ChatFormatting color = charges * 4 > CHARGES * 3 ? ChatFormatting.GREEN : charges * 4 > CHARGES ? ChatFormatting.YELLOW : ChatFormatting.RED;
        tooltip.add(Component.translatable("item.hbm.redcoil_capacitor.desc1"));
        tooltip.add(Component.translatable("item.hbm.redcoil_capacitor.desc2").withStyle(ChatFormatting.AQUA));
        MutableComponent amount = Component.literal(Integer.toString(charges)).withStyle(color);
        tooltip.add(amount.append(Component.literal(" / " + CHARGES).withStyle(ChatFormatting.DARK_GREEN)));
    }
}
