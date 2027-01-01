package com.hbm.item;

import com.hbm.bomb.Detonatable;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Remembers the blocks that it was used on while sneaking, and sets them off from afar. */
public class DetonatorItem extends Item {
    private final boolean multiple;

    /** @param multiple whether it remembers every block or only the last one */
    public DetonatorItem(Properties properties, boolean multiple) {
        super(properties);
        this.multiple = multiple;
    }

    private static List<BlockPos> targets(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.DETONATOR_TARGETS, List.of());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(multiple ? "desc.callmultdet1" : "desc.calldet1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("desc.calldet2").withStyle(ChatFormatting.GRAY));
        if (multiple) {
            tooltip.add(Component.translatable("desc.callmultdet2").withStyle(ChatFormatting.GRAY));
        }
        List<BlockPos> targets = targets(stack);
        if (targets.isEmpty()) {
            tooltip.add(Component.translatable("chat.posnoset").withStyle(ChatFormatting.YELLOW));
        }
        for (int i = 0; i < targets.size(); i++) {
            BlockPos pos = targets.get(i);
            Component line = multiple
                ? Component.translatable("chat.possetaxyz", i + 1, pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GREEN)
                : Component.translatable("chat.possetxyz", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GREEN);
            tooltip.add(line);
        }
    }

    /** Before the block gets to open its menu. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide()) {
            List<BlockPos> targets = new ArrayList<>(multiple ? targets(stack) : List.of());
            BlockPos pos = context.getClickedPos().immutable();
            if (!targets.contains(pos)) {
                targets.add(pos);
            }
            stack.set(HbmDataComponents.DETONATOR_TARGETS, List.copyOf(targets));
            tell(player, Component.literal("[").append(Component.translatable(multiple ? "chat.posadd" : "chat.posset")).append("]").withStyle(ChatFormatting.DARK_GREEN));
            play(player, HbmSoundEvents.ITEM_TECH_BOOP);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            List<BlockPos> targets = targets(stack);
            if (targets.isEmpty()) {
                tell(player, Component.translatable("chat.posnoseterror").withStyle(ChatFormatting.RED));
            } else if (multiple && player.isSecondaryUseActive()) {
                stack.remove(HbmDataComponents.DETONATOR_TARGETS);
                tell(player, Component.translatable("chat.removdedallpos").withStyle(ChatFormatting.YELLOW));
                play(player, HbmSoundEvents.ITEM_TECH_BOOP);
            } else {
                int detonated = (int) targets.stream().filter(pos -> detonate(serverLevel, pos)).count();
                if (multiple) {
                    tell(player, Component.translatable("chat.detonatedmulti", detonated, targets.size()).withStyle(ChatFormatting.DARK_GREEN));
                } else if (detonated > 0) {
                    tell(player, Component.literal("[").append(Component.translatable("chat.detonated")).append("]").withStyle(ChatFormatting.DARK_GREEN));
                } else {
                    tell(player, Component.translatable("chat.postoofarerror").withStyle(ChatFormatting.RED));
                }
                if (detonated > 0) {
                    play(player, HbmSoundEvents.ITEM_TECH_BLEEP);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    static boolean detonate(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof Detonatable bomb && bomb.detonate(level, pos);
    }

    static void tell(Player player, Component message) {
        player.displayClientMessage(message, false);
    }

    static void play(Player player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
