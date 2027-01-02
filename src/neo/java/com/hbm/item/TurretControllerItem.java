package com.hbm.item;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Makes a turret shoot where its holder looks for as long as the button is held. */
public class TurretControllerItem extends Item {
    private static final double RANGE = 200.0D;

    public TurretControllerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos link = stack.get(HbmDataComponents.TURRET_LINK);
        if (link == null) {
            tooltip.add(Component.translatable("desc.turrectcontrol.noconnect").withStyle(ChatFormatting.YELLOW));
            return;
        }
        tooltip.add(Component.translatable("desc.turrectcontrol").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(link.pos().toShortString()).withStyle(ChatFormatting.GREEN));
    }

    @Nullable
    private static TurretBlockEntity turretAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = state.getBlock() instanceof AbstractMultiblockMachineBlock machine ? machine.machineAt(level, state, pos) : level.getBlockEntity(pos);
        return blockEntity instanceof TurretBlockEntity turret ? turret : null;
    }

    /** Before the turret gets to open its menu. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        TurretBlockEntity turret = turretAt(level, context.getClickedPos());
        if (turret == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            stack.set(HbmDataComponents.TURRET_LINK, GlobalPos.of(level.dimension(), turret.getBlockPos().immutable()));
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("chat.turretcontrol.linked"), true);
            }
            level.playSound(null, context.getClickedPos(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.has(HbmDataComponents.TURRET_LINK)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        GlobalPos link = stack.get(HbmDataComponents.TURRET_LINK);
        if (!(level instanceof ServerLevel) || link == null || !link.dimension().equals(level.dimension()) || !level.isLoaded(link.pos())) {
            return;
        }
        TurretBlockEntity turret = turretAt(level, link.pos());
        if (turret != null) {
            turret.command(aim(user));
        }
    }

    private static Vec3 aim(LivingEntity user) {
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(user, entity -> !entity.isSpectator() && entity.isPickable(), RANGE);
        return hit instanceof EntityHitResult entity ? entity.getEntity().getBoundingBox().getCenter() : hit.getLocation();
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}
