package com.hbm.item;

import com.hbm.radiation.RadiationReadout;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DigammaDiagnosticItem extends Item {
    public DigammaDiagnosticItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.PLAYERS, 1.0F, 1.0F);
            RadiationReadout.sendDigammaDiagnostic(player);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
