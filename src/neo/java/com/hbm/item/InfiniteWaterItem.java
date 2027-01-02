package com.hbm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

import java.util.List;
import java.util.Locale;

/** A tank that never runs out of water. How fast it flows depends on the tank. */
public final class InfiniteWaterItem extends Item {
    private static final float BUCKETS_PER_SECOND = 20.0F / 1_000.0F;

    private final int flow;

    /** @param flow mB that come out at a time */
    public InfiniteWaterItem(Properties properties, int flow) {
        super(properties);
        this.flow = flow;
    }

    public IFluidHandlerItem createFluidHandler(ItemStack stack) {
        return new Source(stack, flow);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.canisterinfinite", String.format(Locale.ROOT, "%.0f", flow * BUCKETS_PER_SECOND)).withStyle(ChatFormatting.GREEN));
    }

    private record Source(ItemStack container, int flow) implements IFluidHandlerItem {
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
            return new FluidStack(Fluids.WATER, flow);
        }

        @Override
        public int getTankCapacity(int tank) {
            return flow;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return resource.is(Fluids.WATER) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return maxDrain <= 0 ? FluidStack.EMPTY : new FluidStack(Fluids.WATER, Math.min(maxDrain, flow));
        }
    }
}
