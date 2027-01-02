package com.hbm.item;

import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.minecraft.world.level.Level;

import java.util.List;

/** Drives the bolts that its owner carries into creatures; no armor stops them. */
public class BoltgunItem extends Item implements MeshItem {
    private static final float DAMAGE = 10.0F;

    public BoltgunItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        if (!target.isAlive() || !target.isAttackable()) {
            return false;
        }
        ItemStack bolts = player.getInventory().items.stream().filter(item -> item.is(HbmTags.BOLTS)).findFirst().orElse(ItemStack.EMPTY);
        if (bolts.isEmpty() && !player.hasInfiniteMaterials()) {
            return false;
        }
        Level level = player.level();
        if (level instanceof ServerLevel server) {
            bolts.consume(1, player);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), HbmSoundEvents.ITEM_BOLTGUN, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (target instanceof LivingEntity) {
                target.invulnerableTime = 0;
            }
            target.hurt(level.damageSources().source(com.hbm.registry.HbmDamageTypes.BOLT, player), DAMAGE);
            server.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(0.5D), target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        return true;
    }

    /** Bolts blocks together. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        HbmDataMaps.Bolting bolting = level.getBlockState(pos).getBlockHolder().getData(HbmDataMaps.BOLTING);
        if (bolting == null || player == null) {
            return InteractionResult.PASS;
        }
        if (!player.hasInfiniteMaterials() && !takeBolts(player.getInventory(), bolting.bolts(), level.isClientSide)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, bolting.into().value().defaultBlockState());
            level.playSound(null, pos, HbmSoundEvents.ITEM_BOLTGUN, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean takeBolts(Inventory inventory, SizedIngredient bolts, boolean simulate) {
        int missing = bolts.count();
        List<ItemStack> fitting = inventory.items.stream().filter(bolts.ingredient()).toList();
        if (fitting.stream().mapToInt(ItemStack::getCount).sum() < missing) {
            return false;
        }
        for (ItemStack stack : fitting) {
            if (!simulate) {
                int taken = Math.min(missing, stack.getCount());
                stack.shrink(taken);
                missing -= taken;
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.boltgun.desc").withStyle(ChatFormatting.GRAY));
    }
}
