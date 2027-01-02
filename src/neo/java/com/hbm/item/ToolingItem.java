package com.hbm.item;

import java.util.List;

import com.hbm.api.block.Toolable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** A hand tool for blocks that are {@link Toolable}. */
public class ToolingItem extends Item {
    private final Toolable.Tool tool;

    public ToolingItem(Properties properties, Toolable.Tool tool) {
        super(properties);
        this.tool = tool;
    }

    public Toolable.Tool tool() {
        return tool;
    }

    /** @return how likely a bomb goes off when it is taken apart; tools that last forever are the better ones */
    public static float defusingRisk(ItemStack stack) {
        return stack.isDamageableItem() ? 0.01F : 0.001F;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        var state = level.getBlockState(context.getClickedPos());
        if (!(state.getBlock() instanceof Toolable block) || !block.onTool(level, state, context.getClickedPos(), context.getClickedFace(), context.getPlayer(), tool)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && context.getPlayer() != null) {
            stack.hurtAndBreak(1, context.getPlayer(), LivingEntity.getSlotForHand(context.getHand()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (tool == Toolable.Tool.SCREWDRIVER) {
            tooltip.add(Component.translatable("desc.screwdriver1"));
            tooltip.add(Component.translatable("desc.screwdriver2"));
        } else if (tool == Toolable.Tool.DEFUSER) {
            tooltip.add(Component.translatable("desc.defuser").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("desc.defuserChance", defusingRisk(stack) * 100.0F).withStyle(ChatFormatting.RED));
        }
    }
}
