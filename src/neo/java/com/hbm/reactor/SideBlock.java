package com.hbm.reactor;

import com.hbm.registry.HbmDataMaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * What a block does for the nuclear reactor it touches; {@code data/hbm/data_maps/block/reactor_side_blocks.json}.
 *
 * @param decay    how much faster the rods burn, added to 1
 * @param coreHeat what the heat of the rods is multiplied with
 * @param hullHeat what the heat that reaches the hull is multiplied with
 * @param steam    what the amount of steam is multiplied with
 * @param water    how much water it gives in each tick, in mB
 * @param coolant  how much coolant it makes in each tick out of five times as much water, in mB
 */
public record SideBlock(int decay, double coreHeat, double hullHeat, double steam, int water, int coolant) {
    private static final Codec<Double> FACTOR = Codec.doubleRange(0.0D, 1_000.0D);
    private static final String KEY = "gui.hbm.reactor.side_block";

    public static final Codec<SideBlock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("decay", 0).forGetter(SideBlock::decay),
        FACTOR.optionalFieldOf("core_heat", 1.0D).forGetter(SideBlock::coreHeat),
        FACTOR.optionalFieldOf("hull_heat", 1.0D).forGetter(SideBlock::hullHeat),
        FACTOR.optionalFieldOf("steam", 1.0D).forGetter(SideBlock::steam),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("water", 0).forGetter(SideBlock::water),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("coolant", 0).forGetter(SideBlock::coolant)
    ).apply(instance, SideBlock::new));

    @Nullable
    public static SideBlock of(BlockState state) {
        return state.getBlockHolder().getData(HbmDataMaps.REACTOR_SIDE_BLOCKS);
    }

    public static void addTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof BlockItem item)) {
            return;
        }
        SideBlock block = of(item.getBlock().defaultBlockState());
        if (block == null) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        tooltip.add(Component.translatable(KEY).withStyle(ChatFormatting.DARK_PURPLE));
        if (block.decay > 0) {
            tooltip.add(line("decay", "+" + block.decay, ChatFormatting.GREEN));
        }
        addFactor(tooltip, "core_heat", block.coreHeat);
        addFactor(tooltip, "hull_heat", block.hullHeat);
        addFactor(tooltip, "steam", block.steam);
        if (block.water > 0) {
            tooltip.add(line("water", "+" + block.water + " mB/t", ChatFormatting.GREEN));
        }
        if (block.coolant > 0) {
            tooltip.add(line("coolant", "+" + block.coolant + " mB/t", ChatFormatting.GREEN));
        }
    }

    private static void addFactor(List<Component> tooltip, String name, double factor) {
        if (factor != 1.0D) {
            tooltip.add(line(name, String.format(Locale.ROOT, "%+.0f%%", (factor - 1.0D) * 100.0D), factor > 1.0D ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
    }

    private static Component line(String name, String value, ChatFormatting color) {
        return Component.literal(" ").append(Component.translatable(KEY + "." + name, Component.literal(value).withStyle(color))).withStyle(ChatFormatting.LIGHT_PURPLE);
    }
}
