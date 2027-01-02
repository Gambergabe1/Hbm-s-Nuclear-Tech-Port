package com.hbm.item;

import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Tells launch pads where to send their missiles. */
public class DesignatorItem extends Item {
    private static final double LONG_RANGE = 300.0D;

    public enum Kind {
        /** Takes the block that it is used on. */
        SHORT_RANGE("desc.choosetarget1"),
        /** Takes the block that its holder looks at. */
        LONG_RANGE("desc.choosetarget3"),
        /** Takes coordinates from a screen. */
        MANUAL("desc.choosetarget2");

        private final String hint;

        Kind(String hint) {
            this.hint = hint;
        }
    }

    private final Kind kind;

    public DesignatorItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        MissileTarget target = stack.get(HbmDataComponents.MISSILE_TARGET);
        if (target == null) {
            tooltip.add(Component.translatable(kind.hint).withStyle(ChatFormatting.YELLOW));
        } else {
            tooltip.add(Component.translatable("desc.targetcoord").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("X: " + target.x()).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("Z: " + target.z()).withStyle(ChatFormatting.GREEN));
        }
    }

    private static boolean mark(Level level, Player player, ItemStack stack, BlockPos pos, boolean showPosition) {
        if (level.getBlockState(pos).is(HbmBlocks.LAUNCH_PAD)) {
            return false;
        }
        if (!level.isClientSide) {
            stack.set(HbmDataComponents.MISSILE_TARGET, new MissileTarget(pos.getX(), pos.getZ()));
            player.displayClientMessage(
                (showPosition ? Component.translatable("chat.possetxz", pos.getX(), pos.getZ()) : Component.translatable("chat.posset")).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (kind != Kind.SHORT_RANGE || context.getPlayer() == null
            || !mark(context.getLevel(), context.getPlayer(), context.getItemInHand(), context.getClickedPos(), false)) {
            return InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        switch (kind) {
            case MANUAL -> {
                if (level.isClientSide) {
                    com.hbm.client.screen.DesignatorScreen.open(stack, hand);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
            case LONG_RANGE -> {
                Vec3 eye = player.getEyePosition();
                BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(LONG_RANGE)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
                if (hit.getType() == HitResult.Type.BLOCK && mark(level, player, stack, hit.getBlockPos(), true)) {
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            }
            case SHORT_RANGE -> {
            }
        }
        return InteractionResultHolder.pass(stack);
    }
}
