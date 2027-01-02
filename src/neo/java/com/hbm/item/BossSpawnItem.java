package com.hbm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Releases a boss. */
public final class BossSpawnItem<T extends Mob> extends Item {
    private final Supplier<EntityType<T>> boss;
    private final int height;
    private final Consumer<T> preparation;

    /** @param height how far above the ground it appears */
    public BossSpawnItem(Supplier<EntityType<T>> boss, int height, Consumer<T> preparation, Properties properties) {
        super(properties);
        this.boss = boss;
        this.height = height;
        this.preparation = preparation;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            release(level, context.getClickedPos().relative(context.getClickedFace()), context.getItemInHand(), context.getPlayer());
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult target = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (target.getType() != HitResult.Type.BLOCK || !(level.getBlockState(target.getBlockPos()).getBlock() instanceof LiquidBlock)
            || !player.mayUseItemAt(target.getBlockPos(), target.getDirection(), stack)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            release(serverLevel, target.getBlockPos(), stack, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void release(ServerLevel level, BlockPos pos, ItemStack stack, Player player) {
        T mob = boss.get().create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.SPAWN_EGG, null);
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            mob.setCustomName(stack.getHoverName());
        }
        preparation.accept(mob);
        level.addFreshEntity(mob);
        stack.consume(1, player);
        if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = getDescriptionId() + ".desc";
        if (Language.getInstance().has(key)) {
            Component.translatable(key).getString().lines().map(Component::literal).map(line -> line.withStyle(ChatFormatting.GRAY)).forEach(tooltip::add);
        }
    }
}
