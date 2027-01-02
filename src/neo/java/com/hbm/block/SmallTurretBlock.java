package com.hbm.block;

import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A turret without a menu. Ammunition goes in by hand, and it needs a chip to shoot on its own. */
public final class SmallTurretBlock extends AbstractFacingMachineBlock {
    public static final MapCodec<SmallTurretBlock> CODEC = simpleCodec(SmallTurretBlock::new);

    public SmallTurretBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SmallTurretBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TurretBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof TurretBlockEntity turret) {
                if (tickedLevel.isClientSide) {
                    turret.clientTick();
                } else {
                    turret.serverTick();
                }
            }
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isSecondaryUseActive() || !(level.getBlockEntity(pos) instanceof TurretBlockEntity turret)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        List<String> names = stack.getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of());
        if (!names.isEmpty()) {
            if (!level.isClientSide) {
                turret.install(names);
                player.displayClientMessage(Component.translatable("chat.turret.ownertransfer"), true);
                level.playSound(null, pos, HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (turret.turret() == null || !turret.turret().ammoItems().contains(stack.getItem())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && turret.load(stack.getItem())) {
            stack.consume(1, player);
            level.playSound(null, pos, HbmSoundEvents.WEAPON_RELOAD_TURRET, SoundSource.BLOCKS, 1.0F, 1.0F);
            showRounds(turret, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.getMainHandItem().isEmpty() || player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TurretBlockEntity turret) {
            showRounds(turret, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void showRounds(TurretBlockEntity turret, Player player) {
        player.displayClientMessage(Component.translatable("turret.rounds", turret.getRounds()), true);
    }

    /** The block entity renderer draws it. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}
