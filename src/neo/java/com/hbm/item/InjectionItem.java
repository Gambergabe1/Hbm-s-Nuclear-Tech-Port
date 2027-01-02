package com.hbm.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** A syringe that also works on others. */
public class InjectionItem extends InstantMedicalItem {
    private final SoundEvent sound;
    private final Consumer<LivingEntity> effect;
    private final List<Supplier<ItemStack>> remains;

    public InjectionItem(Properties properties, SoundEvent sound, Consumer<LivingEntity> effect, List<Supplier<ItemStack>> remains) {
        super(properties, sound, (level, living) -> {
            effect.accept(living);
            returnRemains(living, remains);
        }, List.<Component>of());
        this.sound = sound;
        this.effect = effect;
        this.remains = remains;
    }

    private static void returnRemains(LivingEntity user, List<Supplier<ItemStack>> remains) {
        if (user instanceof Player player && !player.hasInfiniteMaterials()) {
            remains.forEach(stack -> ItemHandlerHelper.giveItemToPlayer(player, stack.get()));
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Level level = target.level();
        if (!level.isClientSide()) {
            effect.accept(target);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.consume(1, attacker);
            returnRemains(attacker, remains);
        }
        return true;
    }
}
