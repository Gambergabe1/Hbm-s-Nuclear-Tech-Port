package com.hbm.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Gives its contents away when it is broken, and tells so. */
public final class SmashableCrateBlock extends Block {
    public static final MapCodec<SmashableCrateBlock> CODEC = simpleCodec(SmashableCrateBlock::new);

    public SmashableCrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SmashableCrateBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("chat.crate.cansmash"), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
