package com.hbm.item;

import java.util.List;
import java.util.Locale;

import com.hbm.missile.MissilePart;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Says what the {@code missile_parts} data map knows about it. */
public class MissilePartItem extends LoreItem {
    public MissilePartItem(Properties properties) {
        super(properties);
    }

    static void line(List<Component> lines, String key, Component value) {
        lines.add(Component.translatable(key).withStyle(ChatFormatting.WHITE).append(" ").append(value.copy().withStyle(value.getStyle().getColor() == null ? ChatFormatting.GRAY : ChatFormatting.RESET).withStyle(value.getStyle())));
    }

    static void line(List<Component> lines, String key, String value, ChatFormatting color) {
        line(lines, key, Component.literal(value).withStyle(color));
    }

    static String number(float value) {
        return value == Math.rint(value) ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }

    static String percent(float value) {
        return number(value * 100.0F) + "%";
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        MissilePart part = MissilePart.of(stack.getItemHolder());
        if (part == null) {
            return;
        }
        switch (part.kind()) {
            case MissilePart.Chip chip -> line(lines, "desc.inaccuracy", percent(chip.inaccuracy()), ChatFormatting.GRAY);
            case MissilePart.Tip warhead -> {
                line(lines, "desc.size", warhead.size().label());
                line(lines, "desc.type", warhead.label());
                line(lines, "desc.strength", number(warhead.strength()), ChatFormatting.RED);
                line(lines, "desc.weight", number(warhead.weight()) + "t", ChatFormatting.GRAY);
            }
            case MissilePart.Fuselage fuselage -> {
                line(lines, "desc.topsize", fuselage.top().label());
                line(lines, "desc.botsize", fuselage.bottom().label());
                line(lines, "desc.fueltype", fuselage.fuel().label());
                line(lines, "desc.fuelamnt", fuselage.capacity() + "mB", ChatFormatting.GRAY);
            }
            case MissilePart.Fins fins -> {
                line(lines, "desc.size", fins.size().label());
                line(lines, "desc.inaccuracy", percent(fins.inaccuracy()), ChatFormatting.GRAY);
            }
            case MissilePart.Thruster thruster -> {
                line(lines, "desc.size", thruster.size().label());
                line(lines, "desc.fueltype", thruster.fuel().label());
                line(lines, "desc.fuelcon", number(thruster.consumption()) + "mB/t", ChatFormatting.GRAY);
                line(lines, "desc.payload", number(thruster.lift()) + "t", ChatFormatting.GRAY);
            }
        }
        if (!(part.kind() instanceof MissilePart.Chip)) {
            line(lines, "desc.health", number(part.health()), ChatFormatting.GREEN);
        }
        part.rarity().ifPresent(rarity -> line(lines, "desc.rarity", rarity.label()));
    }
}
