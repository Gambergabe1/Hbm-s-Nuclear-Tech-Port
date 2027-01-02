package com.hbm.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Concrete with a message on it for whoever finds it in ten thousand years. */
public final class WarningMessageBlock extends Block {
    private static final int LINES = 10;

    public WarningMessageBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            for (int line = 1; line <= LINES; line++) {
                player.sendSystemMessage(Component.translatable("desc.block.warning_message." + line).withStyle(ChatFormatting.RED));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
