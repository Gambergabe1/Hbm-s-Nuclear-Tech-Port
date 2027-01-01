package com.hbm.menu;

import com.hbm.blockentity.AbstractJobMachineBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.Supplier;

/** Reads the values that {@link AbstractJobMachineBlockEntity} sends. */
public abstract class AbstractJobMachineMenu extends AbstractMachineMenu {
    private final Supplier<? extends Block> block;

    protected AbstractJobMachineMenu(
        MenuType<?> type,
        int containerId,
        Inventory playerInventory,
        Container container,
        int slotCount,
        ContainerData data,
        int tanks,
        Supplier<? extends Block> block
    ) {
        super(type, containerId, playerInventory, container, slotCount, data, AbstractJobMachineBlockEntity.dataCount(tanks));
        this.block = block;
    }

    @Override
    public final boolean stillValid(Player player) {
        return isMachineStillValid(player, block.get());
    }

    public final int getPower() {
        return getDataValue(0) & 0xFFFF | getDataValue(1) << 16;
    }

    public final int getMaxPower() {
        return Math.max(1, getDataValue(5) & 0xFFFF | getDataValue(6) << 16);
    }

    public final int getOption() {
        return getDataValue(7);
    }

    public final int getProgressScaled(int pixels) {
        return getDataValue(4) == 0 ? 0 : Math.min(pixels, getDataValue(2) * pixels / Math.max(1, getDataValue(3)));
    }

    public final FluidStack getFluid(int tank) {
        int index = AbstractJobMachineBlockEntity.DATA_COUNT + 2 * tank;
        var fluid = BuiltInRegistries.FLUID.byId(getDataValue(index));
        int amount = getDataValue(index + 1);
        return amount <= 0 || fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    protected final boolean moveToBatterySlot(ItemStack stack) {
        return slots.get(AbstractJobMachineBlockEntity.SLOT_BATTERY).mayPlace(stack)
            && moveToSingleSlot(stack, AbstractJobMachineBlockEntity.SLOT_BATTERY);
    }
}
