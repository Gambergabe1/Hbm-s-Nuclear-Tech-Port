package com.hbm.radiation;

import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;

/** Items that blow up once they have been carried around or have been lying on the ground for too long. */
public final class Instability {
    /** How often it is checked, in ticks. */
    public static final int INTERVAL = 20;
    /** The stronger the explosion, the sooner it comes. */
    private static final int LIFETIME = 72_000;
    private static final float DAMAGE = 10_000.0F;

    private Instability() {
    }

    private static int lifetime(int radius) {
        return Math.max(1, LIFETIME / radius);
    }

    /** Lets an item get older by {@link #INTERVAL}. */
    public static void age(ServerLevel level, Entity holder, ItemStack stack) {
        int radius = HbmDataMaps.hazards(stack).explosionRadius();
        if (radius == 0) {
            return;
        }
        int age = stack.getOrDefault(HbmDataComponents.INSTABILITY, 0) + INTERVAL;
        if (age < lifetime(radius)) {
            stack.set(HbmDataComponents.INSTABILITY, age);
            return;
        }
        stack.setCount(0);
        NuclearExplosionEntity.detonate(level, holder.position(), radius, true);
        holder.hurt(level.damageSources().source(HbmDamageTypes.NUCLEAR_BLAST), DAMAGE);
    }

    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity item && item.tickCount % INTERVAL == 0 && item.level() instanceof ServerLevel level) {
            age(level, item, item.getItem());
            if (item.getItem().isEmpty()) {
                item.discard();
            }
        }
    }

    public static void addTooltip(List<Component> tooltip, ItemStack stack, int radius) {
        int lifetime = lifetime(radius);
        int percent = stack.getOrDefault(HbmDataComponents.INSTABILITY, 0) * 100 / lifetime;
        tooltip.add(Component.literal("[").append(Component.translatable("trait.unstable")).append("]").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("desc.hbm.unstable.time", lifetime / 20, radius).withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("desc.hbm.unstable.decay", percent + "%").withStyle(ChatFormatting.RED));
    }
}
