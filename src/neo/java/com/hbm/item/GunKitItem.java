package com.hbm.item;

import com.hbm.gun.GunItem;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Repairs every gun in the hotbar and the other hand. */
public class GunKitItem extends LoreItem {
    private final float repair;
    private final SoundEvent sound;

    /** @param repair how much of a gun's durability it restores */
    public GunKitItem(Properties properties, float repair, SoundEvent sound) {
        super(properties);
        this.repair = repair;
        this.sound = sound;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
            Stream.concat(IntStream.range(0, Inventory.getSelectionSize()).mapToObj(player.getInventory()::getItem), player.getInventory().offhand.stream())
                .filter(gun -> gun.getItem() instanceof GunItem && gun.isDamageableItem())
                .forEach(gun -> gun.setDamageValue(gun.getDamageValue() - Math.round(gun.getMaxDamage() * repair)));
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
