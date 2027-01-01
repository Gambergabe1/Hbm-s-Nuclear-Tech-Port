package com.hbm.item;

import com.hbm.bomb.Detonatable;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import java.util.List;

/** Estimates how many ores or how much of a building there is below, from a few hundred random samples. */
public class SurveyScannerItem extends Item {
    private static final int RANGE = 25;
    private static final int HEIGHT = 15;
    private static final int SAMPLES = 500;

    public SurveyScannerItem(Properties properties) {
        super(properties);
    }

    private static boolean findsStructures(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.SCANS_STRUCTURES, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.surveyscanner.1"));
        tooltip.add(Component.translatable("desc.surveyscanner.2"));
        tooltip.add(Component.translatable("desc.surveyscanner.3", Component.translatable("desc.surveyscanner." + mode(findsStructures(stack)))));
    }

    private static String mode(boolean structures) {
        return structures ? "structures" : "resources";
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            boolean structures = findsStructures(stack);
            boolean switching = player.isSecondaryUseActive();
            if (switching) {
                stack.set(HbmDataComponents.SCANS_STRUCTURES, !structures);
                player.sendSystemMessage(Component.translatable("chat.surveyscanner.switchto." + mode(!structures)));
            } else {
                player.sendSystemMessage(Component.translatable("chat.surveyscanner.level." + mode(structures), scan(level, player.blockPosition(), structures)));
            }
            level.playSound(
                null, player.getX(), player.getY(), player.getZ(),
                switching ? HbmSoundEvents.ITEM_TECH_BOOP : HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static int scan(Level level, BlockPos center, boolean structures) {
        int score = 0;
        RandomSource random = level.getRandom();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < SAMPLES; i++) {
            int x = center.getX() + (int) Mth.clamp(random.nextGaussian() * RANGE / 3.0D, -RANGE, RANGE);
            int z = center.getZ() + (int) Mth.clamp(random.nextGaussian() * RANGE / 3.0D, -RANGE, RANGE);
            if (!level.isLoaded(pos.set(x, center.getY(), z))) {
                continue;
            }
            for (int y = center.getY() + HEIGHT; y >= level.getMinBuildHeight(); y--) {
                BlockState state = level.getBlockState(pos.setY(y));
                if (!state.isAir()) {
                    score += structures ? structureScore(state) : state.is(Tags.Blocks.ORES) ? 1 : 0;
                }
            }
        }
        return score;
    }

    private static int structureScore(BlockState state) {
        if (state.getBlock() instanceof Detonatable) {
            return 100;
        }
        if (state.hasBlockEntity()) {
            return 10;
        }
        if (state.is(Blocks.NETHER_BRICKS)) {
            return 5;
        }
        return state.is(BlockTags.PLANKS) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.GLASS) || state.is(Blocks.STONE_BRICKS) ? 1 : 0;
    }
}
