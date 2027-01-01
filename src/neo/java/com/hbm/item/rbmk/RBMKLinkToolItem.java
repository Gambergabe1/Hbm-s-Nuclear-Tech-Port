package com.hbm.item.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Remembers a reactor column and links consoles to it. The linked column becomes the centre of the console. */
public class RBMKLinkToolItem extends Item {
    public RBMKLinkToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = context.getItemInHand();

        if (state.getBlock() instanceof RBMKColumnBlock) {
            if (!level.isClientSide) {
                stack.set(HbmDataComponents.RBMK_LINK, RBMKColumnBlock.basePos(state, pos));
                tell(context.getPlayer(), "item.rbmk_tool.linked");
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockPos target = stack.get(HbmDataComponents.RBMK_LINK);
        if (target != null && level.getBlockEntity(pos) instanceof RBMKConsoleBlockEntity console) {
            if (!level.isClientSide) {
                console.link(target);
                tell(context.getPlayer(), "item.rbmk_tool.set");
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private static void tell(Player player, String key) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.YELLOW), false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (String line : Component.translatable("item.rbmk_tool.desc").getString().split("\\$")) {
            tooltip.add(Component.literal(line).withStyle(ChatFormatting.YELLOW));
        }
    }
}
