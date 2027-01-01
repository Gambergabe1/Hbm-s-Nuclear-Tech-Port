package com.hbm.item;

import com.hbm.HbmNuclearTech;
import com.hbm.api.fluid.HbmFluidTraits;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/** An item that carries fluid. It stacks while it is empty or full. */
public final class FluidContainerItem extends Item {
    private final int capacity;
    /** The fluids it can hold; if there is none, it is all that any container can hold. */
    @Nullable
    private final TagKey<Fluid> fluids;
    private final boolean returnedByCrafting;

    public FluidContainerItem(Properties properties, int capacity, @Nullable String fluidTag, boolean returnedByCrafting) {
        super(properties);
        this.capacity = capacity;
        this.fluids = fluidTag == null ? null : TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, fluidTag));
        this.returnedByCrafting = returnedByCrafting;
    }

    public static FluidStack getFluid(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.FLUID, SimpleFluidContent.EMPTY).copy();
    }

    public ItemStack filledWith(Fluid fluid) {
        ItemStack stack = new ItemStack(this);
        stack.set(HbmDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(fluid, capacity)));
        return stack;
    }

    private boolean canHold(FluidStack fluid) {
        return fluids == null ? !HbmFluidTraits.noContainer(fluid) : fluid.is(fluids);
    }

    public IFluidHandlerItem createFluidHandler(ItemStack stack) {
        return new FluidHandlerItemStack(HbmDataComponents.FLUID, stack, capacity) {
            @Override
            public boolean isFluidValid(int tank, FluidStack fluid) {
                return canHold(fluid);
            }

            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                return canHold(fluid);
            }
        };
    }

    /** The empty container and one for each fluid that it can hold. */
    public void addVariants(Consumer<ItemStack> output) {
        output.accept(new ItemStack(this));
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid.isSource(fluid.defaultFluidState()) && canHold(new FluidStack(fluid, capacity))) {
                output.accept(filledWith(fluid));
            }
        }
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        int amount = getFluid(stack).getAmount();
        return amount == 0 || amount == capacity ? super.getMaxStackSize(stack) : 1;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return returnedByCrafting && stack.has(HbmDataComponents.FLUID);
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return hasCraftingRemainingItem(stack) ? new ItemStack(this) : ItemStack.EMPTY;
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        return fluid.isEmpty() ? super.getName(stack) : Component.translatable(getDescriptionId() + ".filled", fluid.getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int amount = getFluid(stack).getAmount();
        tooltip.add(Component.literal(amount + " / " + capacity + " mB").withStyle(amount == 0 ? ChatFormatting.GRAY : ChatFormatting.YELLOW));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        int amount = getFluid(stack).getAmount();
        return amount > 0 && amount < capacity;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * (float) getFluid(stack).getAmount() / capacity);
    }
}
