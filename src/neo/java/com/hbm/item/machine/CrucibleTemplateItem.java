package com.hbm.item.machine;

import com.hbm.HbmNuclearTech;
import com.hbm.foundry.Metal;
import com.hbm.recipe.CrucibleAlloyingRecipe;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tells a crucible which alloy to make. */
public final class CrucibleTemplateItem extends Item {
    public CrucibleTemplateItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation recipe) {
        ItemStack stack = new ItemStack(HbmItems.CRUCIBLE_TEMPLATE.get());
        stack.set(HbmDataComponents.CRUCIBLE_RECIPE.get(), recipe);
        return stack;
    }

    @Nullable
    public static CrucibleAlloyingRecipe getRecipe(ItemStack stack, @Nullable Level level) {
        ResourceLocation id = stack.get(HbmDataComponents.CRUCIBLE_RECIPE.get());
        return id != null && level != null && level.getRecipeManager().byKey(id).map(RecipeHolder::value).orElse(null) instanceof CrucibleAlloyingRecipe recipe ? recipe : null;
    }

    /** What the process is called; recipes of other packs have no name and use the fallback. */
    public static Component getProcessName(ResourceLocation recipe, String fallback) {
        return recipe.getNamespace().equals(HbmNuclearTech.MODID)
            ? Component.translatableWithFallback("crucible." + recipe.getPath().substring(recipe.getPath().lastIndexOf('/') + 1), fallback)
            : Component.literal(fallback);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation recipe = stack.get(HbmDataComponents.CRUCIBLE_RECIPE.get());
        return recipe == null
            ? super.getName(stack)
            : Component.empty().append(super.getName(stack)).append(" ").append(getProcessName(recipe, recipe.toString()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("info.templatefolder").withStyle(ChatFormatting.GOLD));
        CrucibleAlloyingRecipe recipe = getRecipe(stack, context.level());
        if (recipe == null) {
            tooltip.add(Component.translatable("info.hbm.template_blank").withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable("info.template_out_p").withStyle(ChatFormatting.BOLD));
        recipe.results().forEach(metal -> tooltip.add(line(metal, flag, ChatFormatting.GREEN)));
        tooltip.add(Component.translatable("info.template_in_p").withStyle(ChatFormatting.BOLD));
        recipe.ingredients().forEach(metal -> tooltip.add(line(metal, flag, ChatFormatting.RED)));
    }

    private static Component line(Metal metal, TooltipFlag flag, ChatFormatting color) {
        return Component.literal(" ").append(metal.describe(flag.hasShiftDown())).withStyle(color);
    }
}
