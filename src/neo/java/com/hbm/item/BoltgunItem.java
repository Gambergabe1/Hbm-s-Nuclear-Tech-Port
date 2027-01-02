package com.hbm.item;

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

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hbm.boltgun.desc").withStyle(ChatFormatting.GRAY));
    }
}
