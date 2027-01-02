package com.hbm.item;

import com.hbm.entity.mob.QuackosEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** The only thing that makes Quackos go away. */
public final class PeasItem extends LoreItem {
    private static final double RANGE = 50.0D;

    public PeasItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        List<QuackosEntity> visitors = level.getEntitiesOfClass(QuackosEntity.class, player.getBoundingBox().inflate(RANGE));
        if (visitors.isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            visitors.forEach(visitor -> visitor.leave(serverLevel));
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
