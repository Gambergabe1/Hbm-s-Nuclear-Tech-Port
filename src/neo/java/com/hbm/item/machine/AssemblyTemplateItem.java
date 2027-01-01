package com.hbm.item.machine;

import com.hbm.recipe.AssemblerRecipe;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tells an assembly machine which recipe to run. */
public final class AssemblyTemplateItem extends Item {
    public AssemblyTemplateItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation recipe) {
        ItemStack stack = HbmItems.ASSEMBLY_TEMPLATE.toStack();
        stack.set(HbmDataComponents.ASSEMBLY_RECIPE.get(), recipe);
        return stack;
    }

    @Nullable
    public static AssemblerRecipe getRecipe(ItemStack stack, RecipeManager recipes) {
        ResourceLocation id = stack.get(HbmDataComponents.ASSEMBLY_RECIPE.get());
        return id == null ? null : recipes.byKey(id)
            .map(holder -> holder.value() instanceof AssemblerRecipe recipe ? recipe : null)
            .orElse(null);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("info.templatefolder").withStyle(ChatFormatting.GOLD));
        Level level = context.level();
        AssemblerRecipe recipe = level == null ? null : getRecipe(stack, level.getRecipeManager());
        if (recipe == null) {
            tooltip.add(Component.translatable("info.hbm.template_blank").withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable("info.template_out").withStyle(ChatFormatting.BOLD));
        tooltip.add(line(recipe.result(), ChatFormatting.GREEN));
        tooltip.add(Component.translatable("info.template_in_p").withStyle(ChatFormatting.BOLD));
        for (SizedIngredient ingredient : recipe.sizedIngredients()) {
            ItemStack[] options = ingredient.getItems();
            if (options.length > 0) {
                ItemStack shown = options[(int) (level.getGameTime() / 20 % options.length)];
                tooltip.add(line(shown.copyWithCount(ingredient.count()), ChatFormatting.RED));
            }
        }
        tooltip.add(Component.translatable("info.template_time").withStyle(ChatFormatting.BOLD));
        tooltip.add(Component.literal(" " + recipe.duration() / 20.0F + " ")
            .append(Component.translatable("info.template_seconds"))
            .withStyle(ChatFormatting.DARK_AQUA));
    }

    private static Component line(ItemStack stack, ChatFormatting color) {
        return Component.literal(" " + stack.getCount() + "x ").append(stack.getHoverName()).withStyle(color);
    }
}
