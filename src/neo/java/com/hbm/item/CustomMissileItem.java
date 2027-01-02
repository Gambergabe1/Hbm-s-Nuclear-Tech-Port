package com.hbm.item;

import java.util.List;

import com.hbm.missile.MissileAssembly;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Put together from parts by a missile assembly station. */
public class CustomMissileItem extends Item {
    public CustomMissileItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        MissileAssembly assembly = MissileAssembly.of(stack);
        if (assembly == null) {
            return;
        }
        assembly.parts().ifPresent(parts -> {
            MissilePartItem.line(lines, "desc.type", parts.warhead().label());
            MissilePartItem.line(lines, "desc.strength", MissilePartItem.number(parts.warhead().strength()), ChatFormatting.RED);
            MissilePartItem.line(lines, "desc.fueltype", parts.fuselage().fuel().label());
            MissilePartItem.line(lines, "desc.fuelamnt", parts.fuselage().capacity() + "mB", ChatFormatting.GRAY);
            MissilePartItem.line(lines, "desc.inaccuracy", MissilePartItem.percent(parts.inaccuracy()), ChatFormatting.GRAY);
            MissilePartItem.line(lines, "desc.size", parts.fuselage().top().label().copy().append(Component.literal("/").withStyle(ChatFormatting.GRAY)).append(parts.fuselage().bottom().label()));
            MissilePartItem.line(lines, "desc.health", MissilePartItem.number(parts.health()), ChatFormatting.GREEN);
        });
    }
}
