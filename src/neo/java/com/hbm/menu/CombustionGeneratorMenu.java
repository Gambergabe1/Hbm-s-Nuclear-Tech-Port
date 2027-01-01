package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.CombustionGeneratorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.FuelSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public final class CombustionGeneratorMenu extends AbstractPoweredMachineMenu {
    public CombustionGeneratorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CombustionGeneratorBlockEntity.SLOT_COUNT), new SimpleContainerData(CombustionGeneratorBlockEntity.dataCount(1)));
    }

    public CombustionGeneratorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_COAL.get(), containerId, playerInventory, container, CombustionGeneratorBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_COAL);
        addSlot(new FilteredSlot(container, CombustionGeneratorBlockEntity.SLOT_BATTERY, 116, 53, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, CombustionGeneratorBlockEntity.SLOT_DRAIN, 44, 17));
        addSlot(new OutputSlot(container, CombustionGeneratorBlockEntity.SLOT_DRAINED, 44, 53));
        addSlot(new FuelSlot(container, CombustionGeneratorBlockEntity.SLOT_FUEL, 80, 53, RecipeType.SMELTING));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    /** How long the fuel still burns, in ticks. */
    public int getBurnTime() {
        return getDataValue(2) & 0xFFFF;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
