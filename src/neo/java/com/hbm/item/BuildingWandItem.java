package com.hbm.item;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Fills the box between two blocks with the block that it was used on while sneaking. Only works in creative mode. */
public class BuildingWandItem extends LoreItem {
    private static final String BLOCK = "block";
    private static final int MAX_VOLUME = 1 << 20;

    public BuildingWandItem(Properties properties) {
        super(properties);
    }

    private static void copy(ItemStack stack, Player player, BlockState state) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(BLOCK, NbtUtils.writeBlockState(state)));
        player.displayClientMessage(Component.translatable("chat.constructionwand.setblock").append(state.getBlock().getName()), false);
    }

    private static BlockState block(ItemStack stack, Level level) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        HolderLookup<net.minecraft.world.level.block.Block> blocks = level.holderLookup(Registries.BLOCK);
        return tag.contains(BLOCK) ? NbtUtils.readBlockState(blocks, tag.getCompound(BLOCK)) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || !player.isCreative()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        GlobalPos corner = stack.get(HbmDataComponents.COMPASS_TARGET);
        if (player.isSecondaryUseActive()) {
            copy(stack, player, level.getBlockState(pos));
        } else if (corner == null || corner.dimension() != level.dimension() || volume(corner.pos(), pos) > MAX_VOLUME) {
            stack.set(HbmDataComponents.COMPASS_TARGET, GlobalPos.of(level.dimension(), pos.immutable()));
            player.displayClientMessage(Component.translatable("chat.posset"), false);
        } else {
            stack.remove(HbmDataComponents.COMPASS_TARGET);
            BlockState state = block(stack, level);
            BlockPos.betweenClosed(corner.pos(), pos).forEach(target -> level.setBlockAndUpdate(target, state));
            player.displayClientMessage(Component.translatable("chat.constructionwand.filled"), false);
        }
        return InteractionResult.CONSUME;
    }

    private static long volume(BlockPos a, BlockPos b) {
        return (Math.abs(a.getX() - b.getX()) + 1L) * (Math.abs(a.getY() - b.getY()) + 1L) * (Math.abs(a.getZ() - b.getZ()) + 1L);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive() || !player.isCreative()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide()) {
            copy(stack, player, Blocks.AIR.defaultBlockState());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
