package com.hbm.item.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/** Tells a machine which recipe to run. The tooltip lists what goes in and what comes out. */
public abstract class MachineTemplateItem<R extends Recipe<?>> extends Item {
    private final Supplier<DataComponentType<ResourceLocation>> component;
    private final Class<R> recipeClass;

    protected MachineTemplateItem(Properties properties, Supplier<DataComponentType<ResourceLocation>> component, Class<R> recipeClass) {
        super(properties);
        this.component = component;
        this.recipeClass = recipeClass;
    }

    protected final ItemStack createFor(ResourceLocation recipe) {
        ItemStack stack = new ItemStack(this);
        stack.set(component.get(), recipe);
        return stack;
    }

    @Nullable
    protected final ResourceLocation getRecipeId(ItemStack stack) {
        return stack.get(component.get());
    }

    @Nullable
    protected final R findRecipe(ItemStack stack, RecipeManager recipes) {
        ResourceLocation id = getRecipeId(stack);
        return id == null ? null : recipes.byKey(id)
            .filter(holder -> recipeClass.isInstance(holder.value()))
            .map(holder -> recipeClass.cast(holder.value()))
            .orElse(null);
    }

    protected abstract List<ItemStack> results(R recipe);

    protected abstract List<FluidStack> fluidResults(R recipe);

    protected abstract List<SizedIngredient> ingredients(R recipe);

    /** One example for each fluid the recipe takes. */
    protected abstract List<FluidStack> fluidIngredients(R recipe);

    protected abstract int duration(R recipe);

    @Override
    public final void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("info.templatefolder").withStyle(ChatFormatting.GOLD));
        Level level = context.level();
        R recipe = level == null ? null : findRecipe(stack, level.getRecipeManager());
        if (recipe == null) {
            tooltip.add(Component.translatable("info.hbm.template_blank").withStyle(ChatFormatting.RED));
            return;
        }
        List<ItemStack> results = results(recipe);
        List<FluidStack> fluidResults = fluidResults(recipe);
        boolean oneResult = results.size() + fluidResults.size() == 1;
        tooltip.add(Component.translatable(oneResult ? "info.template_out" : "info.template_out_p").withStyle(ChatFormatting.BOLD));
        results.forEach(result -> tooltip.add(line(result, ChatFormatting.GREEN)));
        fluidResults.forEach(result -> tooltip.add(line(result, ChatFormatting.AQUA)));

        tooltip.add(Component.translatable("info.template_in_p").withStyle(ChatFormatting.BOLD));
        for (SizedIngredient ingredient : ingredients(recipe)) {
            ItemStack[] options = ingredient.getItems();
            if (options.length > 0) {
                ItemStack shown = options[(int) (level.getGameTime() / 20 % options.length)];
                tooltip.add(line(shown.copyWithCount(ingredient.count()), ChatFormatting.RED));
            }
        }
        fluidIngredients(recipe).forEach(fluid -> tooltip.add(line(fluid, ChatFormatting.YELLOW)));

        tooltip.add(Component.translatable("info.template_time").withStyle(ChatFormatting.BOLD));
        tooltip.add(Component.literal(" " + duration(recipe) / 20.0F + " ")
            .append(Component.translatable("info.template_seconds"))
            .withStyle(ChatFormatting.DARK_AQUA));
    }

    private static Component line(ItemStack stack, ChatFormatting color) {
        return Component.literal(" " + stack.getCount() + "x ").append(stack.getHoverName()).withStyle(color);
    }

    private static Component line(FluidStack fluid, ChatFormatting color) {
        return Component.literal(" " + fluid.getAmount() + "mB ").append(fluid.getHoverName()).withStyle(color);
    }
}
