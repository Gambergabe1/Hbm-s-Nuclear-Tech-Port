package com.hbm.block;

import com.hbm.blockentity.FireworkBatteryBlockEntity;
import com.hbm.registry.HbmItems;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Writes a message into the sky, letter by letter, while it gets a redstone signal. */
public final class FireworkBatteryBlock extends BaseEntityBlock {
    public static final MapCodec<FireworkBatteryBlock> CODEC = simpleCodec(FireworkBatteryBlock::new);
    private static final int CHARGES_PER_GUNPOWDER = 3;
    private static final int TOOLTIP_LINES = 5;

    public FireworkBatteryBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FireworkBatteryBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FireworkBatteryBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof FireworkBatteryBlockEntity battery) {
                battery.serverTick((ServerLevel) serverLevel);
            }
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FireworkBatteryBlockEntity battery)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int used = 1;
        if (stack.is(Items.GUNPOWDER) || stack.is(HbmItems.SULFUR.get())) {
            used = stack.getCount();
            if (!level.isClientSide) {
                battery.addCharges(used * (stack.is(Items.GUNPOWDER) ? CHARGES_PER_GUNPOWDER : 1));
            }
        } else if (stack.getItem() instanceof DyeItem dye) {
            if (!level.isClientSide) {
                battery.setColor(dye.getDyeColor().getFireworkColor());
            }
        } else if (stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME)) {
            if (!level.isClientSide) {
                battery.setMessage(stack.getHoverName().getString());
            }
        } else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(used, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FireworkBatteryBlockEntity battery) {
            player.sendSystemMessage(getName().withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.translatable("tile.fireworks.charges", battery.getCharges()).withStyle(ChatFormatting.YELLOW));
            player.sendSystemMessage(Component.translatable("tile.fireworks.color", String.format("%06x", battery.getColor())).withStyle(ChatFormatting.YELLOW));
            player.sendSystemMessage(Component.translatable("tile.fireworks.message", battery.getMessage()).withStyle(ChatFormatting.YELLOW));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int line = 1; line <= TOOLTIP_LINES; line++) {
            tooltip.add(Component.literal(line > 2 ? " " : "").append(Component.translatable("desc.fireworks." + line)).withStyle(ChatFormatting.GRAY));
        }
    }
}
