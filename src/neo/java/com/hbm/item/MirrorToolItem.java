package com.hbm.item;

import java.util.List;

import com.hbm.block.SolarBoilerBlock;
import com.hbm.blockentity.SolarMirrorBlockEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.util.LegacyTooltipUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Turns mirrors towards a solar boiler: one at a time, or all in an area of 5 by 5 blocks while sneaking. */
public final class MirrorToolItem extends Item {
    private static final int AREA = 2;

    public MirrorToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);
        if (state.getBlock() instanceof SolarBoilerBlock boiler) {
            if (!level.isClientSide) {
                stack.set(HbmDataComponents.LINKED_POS, boiler.originOf(state, clicked).immutable());
                if (context.getPlayer() != null) {
                    context.getPlayer().sendSystemMessage(Component.translatable("item.mirror_tool.linked").withStyle(ChatFormatting.YELLOW));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockPos target = stack.get(HbmDataComponents.LINKED_POS);
        if (target == null || !(level.getBlockEntity(clicked) instanceof SolarMirrorBlockEntity)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int area = context.isSecondaryUseActive() ? AREA : 0;
            for (BlockPos pos : BlockPos.betweenClosed(clicked.offset(-area, 0, -area), clicked.offset(area, 0, area))) {
                if (level.getBlockEntity(pos) instanceof SolarMirrorBlockEntity mirror) {
                    mirror.aimAt(target);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LegacyTooltipUtil.appendLegacyDescription(this, stack, tooltip);
    }
}
