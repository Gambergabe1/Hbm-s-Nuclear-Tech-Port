package com.hbm.item;

import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** Gives more of whatever is asked for, and swallows everything else. */
public final class InfiniteBarrelItem extends Item {
    private static final int FLOW = 50;
    private static final float BUCKETS_PER_SECOND = FLOW * 20.0F / 1_000.0F;

    public InfiniteBarrelItem(Properties properties) {
        super(properties);
    }

    public IFluidHandlerItem createFluidHandler(ItemStack stack) {
        return new Source(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.canisterinfinite", String.format(Locale.ROOT, "%.0f", BUCKETS_PER_SECOND)).withStyle(ChatFormatting.GREEN));
    }

    /** It does not know which fluid to give unless it is asked for one. */
    private record Source(ItemStack container) implements IFluidHandlerItem {
        @Override
        public ItemStack getContainer() {
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return resource.getAmount();
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return resource.isEmpty() ? FluidStack.EMPTY : resource.copyWithAmount(Math.min(resource.getAmount(), FLOW));
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
