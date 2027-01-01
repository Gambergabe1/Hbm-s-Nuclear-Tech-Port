package com.hbm.item.rbmk;

import com.hbm.rbmk.RBMKFuelState;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Fuel taken out of a rod. Grades 0-4 are depletion, 5-9 the same with high xenon poisoning. */
public class RBMKPelletItem extends Item {
    public static final int GRADES = 10;
    private static final String[] DEPLETION = {
        "Brand New", "Barely Depleted", "Moderately Depleted", "Highly Depleted", "Fully Depleted"
    };
    private static final ChatFormatting[] DEPLETION_COLORS = {
        ChatFormatting.GOLD, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.DARK_GREEN, ChatFormatting.DARK_GRAY
    };

    private final String fullName;

    public RBMKPelletItem(Properties properties, String fullName) {
        super(properties);
        this.fullName = fullName;
    }

    public static int grade(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(HbmDataComponents.RBMK_PELLET_GRADE, 0), 0, GRADES - 1);
    }

    public static ItemStack withGrade(Item pellet, int count, int grade) {
        ItemStack stack = new ItemStack(pellet, count);
        if (grade > 0) {
            stack.set(HbmDataComponents.RBMK_PELLET_GRADE, grade);
        }
        return stack;
    }

    public static ItemStack fromRod(RBMKFuelRodItem rod, ItemStack rodStack) {
        RBMKFuelState state = rod.state(rodStack);
        int depletion = 4 - Mth.clamp((int) Math.ceil(rod.fuel().enrichment(state) * 5.0D - 1.0D), 0, 4);
        return withGrade(rod.pellet(), 8, depletion + (state.xenon() >= 50.0D ? 5 : 0));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int grade = grade(stack);
        tooltip.add(Component.literal(fullName).withStyle(ChatFormatting.ITALIC));
        tooltip.add(Component.literal("Pellet for recycling").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.literal(DEPLETION[grade % 5]).withStyle(DEPLETION_COLORS[grade % 5]));
        if (grade >= 5) {
            tooltip.add(Component.literal("High Xenon Poison").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
