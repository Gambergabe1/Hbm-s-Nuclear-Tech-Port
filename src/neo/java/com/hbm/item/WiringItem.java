package com.hbm.item;

import java.util.List;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Strings wires from one pylon to the next. */
public final class WiringItem extends Item {
    public WiringItem(Properties properties) {
        super(properties);
    }

    @Nullable
    private static PylonBlockEntity pylonAt(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = state.getBlock() instanceof AbstractMultiblockMachineBlock machine ? machine.machineAt(level, state, pos) : level.getBlockEntity(pos);
        return blockEntity instanceof PylonBlockEntity pylon ? pylon : null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Component message = use(context.getItemInHand(), level, context.getClickedPos(), player.isShiftKeyDown());
            if (message != null) {
                player.sendSystemMessage(message);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Returns what to tell the player. */
    @Nullable
    private static Component use(ItemStack stack, Level level, BlockPos clicked, boolean sneaking) {
        PylonBlockEntity pylon = pylonAt(level, clicked);
        BlockPos start = stack.get(HbmDataComponents.LINKED_POS);
        if (sneaking) {
            if (pylon != null) {
                BlockPos pos = pylon.getBlockPos();
                stack.set(HbmDataComponents.LINKED_POS, pos);
                return Component.translatable("chat.wiring.start", pos.getX(), pos.getY(), pos.getZ());
            }
            return stack.remove(HbmDataComponents.LINKED_POS) == null ? null : Component.translatable("chat.wiring.cleared");
        }
        if (start == null) {
            return null;
        }
        PylonBlockEntity first = pylon == null ? null : pylonAt(level, start);
        if (first == null) {
            return Component.translatable("chat.wiring.measure", (int) Math.sqrt(start.distSqr(clicked)));
        }
        return switch (pylon.connect(first)) {
            case CONNECTED -> Component.translatable("chat.wiring.connected");
            case SAME_PYLON -> Component.translatable("chat.wiring.noself");
            case DIFFERENT_WIRES -> Component.translatable("chat.wiring.notcompatible");
            case TOO_FAR -> Component.translatable("chat.wiring.tofar", (int) Math.ceil(pylon.distanceTo(first)), pylon.rangeTo(first));
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos start = stack.get(HbmDataComponents.LINKED_POS);
        if (start != null) {
            tooltip.add(Component.translatable("desc.wiring.start", start.getX(), start.getY(), start.getZ()));
            return;
        }
        for (int line = 1; line <= 4; line++) {
            tooltip.add(Component.translatable("desc.wiring." + line));
        }
    }
}
