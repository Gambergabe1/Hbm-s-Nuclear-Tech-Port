package com.hbm.item;

import com.hbm.registry.HbmSoundEvents;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A battery with a voice, which gets lower the less charge it has. */
public class PotatosItem extends BatteryItem {
    private static final int INTERVAL = 250;

    public PotatosItem(Properties properties, int capacity, int chargeRate, int dischargeRate) {
        super(properties, capacity, chargeRate, dischargeRate);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && entity instanceof Player player && (selected || player.getOffhandItem() == stack)
            && getStoredEnergy(stack) > 0 && level.random.nextInt(INTERVAL) == 0) {
            float pitch = (float) getStoredEnergy(stack) / getCapacity() * 0.5F + 0.5F;
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.POTATOS_RANDOM, SoundSource.PLAYERS, 1.0F, pitch);
        }
    }
}
