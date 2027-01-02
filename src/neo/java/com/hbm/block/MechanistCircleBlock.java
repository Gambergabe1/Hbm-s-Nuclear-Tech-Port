package com.hbm.block;

import com.hbm.entity.mob.BallsOTronEntity;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/** Calls down the worm once somebody brings the key. */
public final class MechanistCircleBlock extends Block {
    private static final int HEIGHT = 240;

    public MechanistCircleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(HbmItems.MECH_KEY.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel serverLevel) {
            BallsOTronEntity worm = HbmEntityTypes.ENTITY_BALLS_O_TRON.get().create(serverLevel);
            if (worm != null) {
                stack.consume(1, player);
                worm.moveTo(pos.getX() + 0.5D, pos.getY() + HEIGHT, pos.getZ() + 0.5D, 0.0F, 90.0F);
                worm.setDeltaMovement(0.0D, -1.0D, 0.0D);
                worm.setHome(pos);
                level.addFreshEntity(worm);
                level.setBlockAndUpdate(pos, HbmBlocks.BRICK_JUNGLE_CRACKED.get().defaultBlockState());
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tile.brick_jungle_circle.desc").withStyle(ChatFormatting.GRAY));
    }
}
