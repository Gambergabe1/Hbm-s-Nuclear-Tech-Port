package com.hbm.item;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Takes the player to the block that they look at. */
public final class RodOfDiscordItem extends LoreItem {
    private static final double RANGE = 100.0D;
    private static final int PARTICLES = 32;

    public RodOfDiscordItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player.pick(RANGE, 1.0F, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            player.stopRiding();
            playSound(level, player);
            Direction side = hit.getDirection();
            Vec3 target = hit.getLocation().add(side.getStepX(), side.getStepY() - 1.0D, side.getStepZ());
            player.teleportTo(target.x, target.y, target.z);
            playSound(level, player);
            player.resetFallDistance();
        }
        RandomSource random = player.getRandom();
        for (int i = 0; i < PARTICLES; i++) {
            level.addParticle(ParticleTypes.PORTAL, player.getX(), player.getY() + random.nextDouble() * 2.0D, player.getZ(), random.nextGaussian(), 0.0D, random.nextGaussian());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void playSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
