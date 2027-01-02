package com.hbm.client;

import com.hbm.config.BombConfig;
import com.hbm.missile.Missile;
import com.hbm.missile.Warhead;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/** Says what a missile does, going by its entry in the data map. */
public final class MissileTooltip {
    private static final float FALLOUT_RANGE = 2.5F;

    private MissileTooltip() {
    }

    public static void addTooltip(ItemTooltipEvent event) {
        Missile missile = Missile.of(event.getItemStack());
        if (missile == null) {
            return;
        }
        List<Component> lines = event.getToolTip();
        missile.label().ifPresent(label -> lines.add(Component.literal("[").append(label).append("]").withStyle(label.getStyle())));
        if (missile.interceptor().isPresent()) {
            lines.add(Component.translatable("desc.abmissile1").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (missile.split().isPresent()) {
            Missile.Split split = missile.split().get();
            describe(split.into().warhead(), lines);
            add(lines, "desc.count", split.count(), ChatFormatting.YELLOW);
        } else {
            describe(missile.warhead(), lines);
        }
    }

    private static void describe(Warhead warhead, List<Component> lines) {
        warhead.blast().ifPresent(blast -> {
            add(lines, "desc.radius", blast.radius(), ChatFormatting.YELLOW);
            if (blast.depth() > 0) {
                add(lines, "desc.depth", blast.depth(), ChatFormatting.GRAY);
            }
            if (blast.fallout() && BombConfig.falloutEnabled()) {
                lines.add(Component.literal("[").append(Component.translatable("trait.fallout")).append("]").withStyle(ChatFormatting.DARK_GREEN));
                add(lines, "desc.radius", Math.round(blast.radius() * FALLOUT_RANGE * BombConfig.falloutRange()), ChatFormatting.GREEN);
            }
        });
        warhead.heat().ifPresent(heat -> add(lines, "desc.radius", heat.radius(), heat.cold() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        if (warhead.impact().emp() > 0) {
            add(lines, "desc.radius", warhead.impact().emp(), ChatFormatting.AQUA);
        }
        if (warhead.impact().energySphere().radius() > 0) {
            add(lines, "desc.radius", warhead.impact().energySphere().radius(), ChatFormatting.YELLOW);
        }
    }

    private static void add(List<Component> lines, String key, int value, ChatFormatting color) {
        lines.add(Component.literal(" ").append(Component.translatable(key, value)).withStyle(color));
    }
}
