package com.hbm.radar;

import com.hbm.entity.projectile.BombletEntity;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.missile.Missile;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.hbm.registry.HbmTags;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** What a radar takes something in the sky for. Their order is that of the symbols on the screen. */
public enum RadarContact {
    TIER_0,
    TIER_1,
    TIER_2,
    TIER_3,
    TIER_4,
    SIZE_10,
    SIZE_10_15,
    SIZE_15,
    SIZE_15_20,
    SIZE_20,
    INTERCEPTOR,
    BOMBLET,
    PLAYER;

    public static final int TIERS = 5;

    /** Null if radars do not see it. */
    @Nullable
    public static RadarContact of(Entity entity) {
        if (entity instanceof Player) {
            return entity.isSpectator() ? null : PLAYER;
        }
        if (entity instanceof BombletEntity) {
            return BOMBLET;
        }
        if (!entity.getType().is(HbmTags.MISSILES)) {
            return null;
        }
        Missile missile = entity instanceof MissileEntity flying ? flying.missile() : null;
        if (missile == null) {
            return TIER_1;
        }
        MissileAssembly assembly = MissileAssembly.of(((MissileEntity) entity).getItem());
        if (assembly != null) {
            return assembly.parts().map(MissileAssembly.Parts::fuselage).map(RadarContact::ofSize).orElse(SIZE_10);
        }
        return missile.interceptor().isPresent() ? INTERCEPTOR : values()[Mth.clamp(missile.tier(), 0, TIERS - 1)];
    }

    private static RadarContact ofSize(MissilePart.Fuselage fuselage) {
        return switch (fuselage.bottom()) {
            case SMALL -> SIZE_10;
            case MEDIUM -> fuselage.top() == MissilePart.Size.SMALL ? SIZE_10_15 : SIZE_15;
            case LARGE -> fuselage.top() == MissilePart.Size.LARGE ? SIZE_20 : SIZE_15_20;
        };
    }

    public Component label() {
        return Component.translatable("radar.hbm." + name().toLowerCase(Locale.ROOT));
    }
}
