package com.hbm.api.fluid;

import com.hbm.item.FluidContainerItem;
import com.hbm.item.JetpackItem;
import com.hbm.registry.HbmFluidItems;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

import java.util.List;

/** Lets machines empty and fill buckets, fluid containers and the items that stand for a fixed amount of a fluid. */
public final class HbmFluidContainers {
    /** @param empty what is left without the fluid, or air if the item is the fluid itself */
    private record Container(Item full, Item empty, FluidStack fluid) {
        private static Container of(ItemLike full, ItemLike empty, HbmFluids.FluidEntry fluid, int amount) {
            return new Container(full.asItem(), empty.asItem(), new FluidStack(fluid.source().get(), amount));
        }
    }

    private HbmFluidContainers() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        // NeoForge only does this for items that are exactly of the class BucketItem.
        HbmFluidItems.ITEMS.getEntries().forEach(bucket ->
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new FluidBucketWrapper(stack), bucket.get()));

        for (FluidContainerItem item : HbmItems.fluidContainers()) {
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> item.createFluidHandler(stack), item);
        }

        HbmItems.ITEMS.getEntries().stream().map(holder -> (Item) holder.get()).filter(JetpackItem.class::isInstance).forEach(jetpack ->
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> ((JetpackItem) jetpack).createFluidHandler(stack), jetpack));

        HbmItems.INFINITE_WATER_TANKS.forEach(tank ->
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> tank.get().createFluidHandler(stack), tank));

        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> HbmItems.FLUID_BARREL_INFINITE.get().createFluidHandler(stack), HbmItems.FLUID_BARREL_INFINITE);

        List<Container> containers = List.of(
            Container.of(HbmItems.NUGGET_MERCURY, Items.AIR, HbmFluids.MERCURY, 125),
            Container.of(HbmItems.BOTTLE_MERCURY, Items.GLASS_BOTTLE, HbmFluids.MERCURY, 1_000),
            Container.of(HbmItems.IV_XP, HbmItems.IV_XP_EMPTY, HbmFluids.EXPERIENCE, 100),
            Container.of(HbmItems.PARTICLE_HYDROGEN, HbmItems.PARTICLE_EMPTY, HbmFluids.HYDROGEN, 1_000),
            Container.of(HbmItems.PARTICLE_AMAT, HbmItems.PARTICLE_EMPTY, HbmFluids.AMAT, 1_000),
            Container.of(HbmItems.PARTICLE_ASCHRAB, HbmItems.PARTICLE_EMPTY, HbmFluids.ASCHRAB, 1_000)
        );
        containers.stream()
            .flatMap(container -> List.of(container.full, container.empty).stream())
            .filter(item -> item != Items.AIR)
            .distinct()
            .forEach(item -> event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new Handler(stack, containers), item));
    }

    private static final class Handler implements IFluidHandlerItem {
        private final List<Container> containers;
        private ItemStack stack;

        private Handler(ItemStack stack, List<Container> containers) {
            this.stack = stack;
            this.containers = containers;
        }

        @Override
        public ItemStack getContainer() {
            return stack;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return containers.stream()
                .filter(container -> stack.is(container.full))
                .findFirst()
                .map(container -> container.fluid.copy())
                .orElse(FluidStack.EMPTY);
        }

        @Override
        public int getTankCapacity(int tank) {
            return containers.stream()
                .filter(container -> stack.is(container.full) || stack.is(container.empty))
                .mapToInt(container -> container.fluid.getAmount())
                .max()
                .orElse(0);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack fluid) {
            return containers.stream().anyMatch(container ->
                (stack.is(container.full) || stack.is(container.empty)) && FluidStack.isSameFluidSameComponents(fluid, container.fluid));
        }

        /** Only takes the full amount, and only into a single item. */
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (stack.getCount() != 1) {
                return 0;
            }
            for (Container container : containers) {
                int amount = container.fluid.getAmount();
                if (stack.is(container.empty) && resource.getAmount() >= amount && FluidStack.isSameFluidSameComponents(resource, container.fluid)) {
                    if (action.execute()) {
                        stack = new ItemStack(container.full);
                    }
                    return amount;
                }
            }
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.isSameFluidSameComponents(resource, getFluidInTank(0)) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        /** Only gives the full amount, and only out of a single item. */
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (stack.getCount() != 1) {
                return FluidStack.EMPTY;
            }
            for (Container container : containers) {
                if (stack.is(container.full) && maxDrain >= container.fluid.getAmount()) {
                    if (action.execute()) {
                        stack = new ItemStack(container.empty);
                    }
                    return container.fluid.copy();
                }
            }
            return FluidStack.EMPTY;
        }
    }
}
