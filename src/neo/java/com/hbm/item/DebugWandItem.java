package com.hbm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.RandomizableContainer;

import java.util.List;

/** Kills what one looks at. While sneaking, it puts a chest with loot on the ground there. */
public final class DebugWandItem extends Item {
    private static final double KILL_RANGE = 50.0D;
    private static final double CHEST_RANGE = 500.0D;

    public DebugWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            if (player.isShiftKeyDown()) {
                placeChest(serverLevel, player);
            } else if (target(player) instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity victim) {
                victim.kill();
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private static HitResult target(Player player) {
        return ProjectileUtil.getHitResultOnViewVector(player, Entity::isPickable, KILL_RANGE);
    }

    private static void placeChest(ServerLevel level, Player player) {
        if (player.pick(CHEST_RANGE, 1.0F, false) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, hit.getBlockPos());
            if (player.mayUseItemAt(pos, Direction.UP, player.getUseItem()) && level.mayInteract(player, pos)) {
                level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
                RandomizableContainer.setBlockEntityLootTable(level, level.random, pos, BuiltInLootTables.SIMPLE_DUNGEON);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.debugwand").withStyle(ChatFormatting.GRAY));
    }
}
