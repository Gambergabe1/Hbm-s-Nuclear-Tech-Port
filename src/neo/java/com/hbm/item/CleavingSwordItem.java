package com.hbm.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A blade that goes through everything in front of its wielder with one swing. */
public class CleavingSwordItem extends SwordItem implements MeshItem {
    private static final double REACH = 5.0D;
    /** Everything within 60 degrees of where the wielder looks. */
    private static final double WIDTH = 0.5D;
    private static final int COOLDOWN = 15;

    public CleavingSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    /** What one swing does to each of them. */
    protected float cleaveDamage(ItemStack stack, Player player) {
        return (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    protected void afterCleave(ItemStack stack) {
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            float damage = cleaveDamage(stack, player);
            boolean hit = false;
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(REACH),
                entity -> entity != player && entity.isAlive() && !entity.isSpectator() && !player.isAlliedTo(entity))) {
                Vec3 way = target.getBoundingBox().getCenter().subtract(eye);
                if (way.length() <= REACH + target.getBbWidth() * 0.5D && way.normalize().dot(look) >= WIDTH && player.hasLineOfSight(target)) {
                    hit |= target.hurt(level.damageSources().playerAttack(player), damage);
                }
            }
            Vec3 front = eye.add(look.scale(1.5D));
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y - 0.2D, front.z, 3, 0.6D, 0.2D, 0.6D, 0.0D);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (hit) {
                afterCleave(stack);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
