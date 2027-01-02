package com.hbm.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** A rag gets wet in water. When there is none, there are other ways. */
public class RagItem extends LoreItem {
    private final Supplier<? extends ItemLike> damp;
    private final Supplier<? extends ItemLike> soaked;

    public RagItem(Properties properties, Supplier<? extends ItemLike> damp, Supplier<? extends ItemLike> soaked) {
        super(properties);
        this.damp = damp;
        this.soaked = soaked;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.level().isClientSide() && entity.isInWater()) {
            entity.setItem(new ItemStack(damp.get(), stack.getCount()));
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(ItemUtils.createFilledResult(stack, player, new ItemStack(soaked.get())), level.isClientSide());
    }
}
