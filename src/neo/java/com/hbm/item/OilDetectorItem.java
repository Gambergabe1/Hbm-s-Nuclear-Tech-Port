package com.hbm.item;

import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Looks for oil in the ground below and at random places nearby, so it overlooks small deposits. */
public class OilDetectorItem extends Item {
    private static final int RANGE = 25;
    private static final int SAMPLES = 50;
    private static final int HEADROOM = 15;
    private static final int COOLDOWN = 20;

    public OilDetectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            player.displayClientMessage(scan(level, player.blockPosition()), false);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    private static Component scan(Level level, BlockPos pos) {
        if (isBelow(level, pos, HbmBlocks.ORE_BEDROCK_OIL.get())) {
            return Component.translatable("item.oil_detector.bullseyeBedrock").withStyle(ChatFormatting.DARK_GREEN);
        }
        if (isBelow(level, pos, HbmBlocks.ORE_OIL.get())) {
            return Component.translatable("item.oil_detector.bullseye").withStyle(ChatFormatting.GREEN);
        }
        for (int i = 0; i < SAMPLES; i++) {
            BlockPos sample = pos.offset(offset(level), 0, offset(level));
            if (!level.isLoaded(sample)) {
                continue;
            }
            if (isBelow(level, sample, HbmBlocks.ORE_BEDROCK_OIL.get())) {
                return Component.translatable("item.oil_detector.detectedBedrock").withStyle(ChatFormatting.GOLD);
            }
            if (isBelow(level, sample, HbmBlocks.ORE_OIL.get())) {
                return Component.translatable("item.oil_detector.detected").withStyle(ChatFormatting.YELLOW);
            }
        }
        return Component.translatable("item.oil_detector.noOil").withStyle(ChatFormatting.RED);
    }

    private static int offset(Level level) {
        return (int) Mth.clamp(level.random.nextGaussian() * RANGE / 2.0D, -RANGE, RANGE);
    }

    private static boolean isBelow(Level level, BlockPos pos, Block ore) {
        for (BlockPos.MutableBlockPos current = pos.above(HEADROOM).mutable(); current.getY() >= level.getMinBuildHeight(); current.move(0, -1, 0)) {
            if (level.getBlockState(current).is(ore)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.oil_detector.desc1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.oil_detector.desc2").withStyle(ChatFormatting.GRAY));
    }
}
