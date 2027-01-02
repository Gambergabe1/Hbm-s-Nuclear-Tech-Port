package com.hbm.gun;

import com.hbm.config.BombConfig;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Items that go off when they are dropped; what they do is in the {@link HbmDataMaps#VOLATILE_ITEMS} data map. */
public final class VolatileItems {
    private VolatileItems() {
    }

    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item) || !(item.level() instanceof ServerLevel level) || item.isRemoved()
            || !item.onGround() && !item.isOnFire()) {
            return;
        }
        VolatileItem effect = item.getItem().getItemHolder().getData(HbmDataMaps.VOLATILE_ITEMS);
        if (effect != null && BombConfig.volatileItems()) {
            item.discard();
            Ammunition.Impact impact = effect.impact();
            BulletImpact.apply(level, item, item.getOwner(), impact, impact.explosion().isPresent(), item.position(), item.blockPosition());
            effect.lifts().ifPresent(levitation -> levitation.lift(level, item.blockPosition()));
        }
    }
}
