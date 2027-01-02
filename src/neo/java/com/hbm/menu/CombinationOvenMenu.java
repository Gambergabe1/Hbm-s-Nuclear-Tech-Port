package com.hbm.menu;

import com.hbm.blockentity.CombinationOvenBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.CombinationRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class CombinationOvenMenu extends AbstractPoweredMachineMenu {
    private static final int TANKS = 1;

    public CombinationOvenMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(CombinationOvenBlockEntity.SLOT_COUNT),
            new SimpleContainerData(CombinationOvenBlockEntity.dataCount(TANKS))
        );
    }

    public CombinationOvenMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.FURNACE_COMBINATION.get(), containerId, playerInventory, container, CombinationOvenBlockEntity.SLOT_COUNT, data, TANKS,
            HbmBlocks.FURNACE_COMBINATION
        );
        addSlot(new FilteredSlot(
            container, CombinationOvenBlockEntity.SLOT_INPUT, 26, 36,
            stack -> CombinationRecipe.find(playerInventory.player.level(), stack) != null
        ));
        addSlot(new OutputSlot(container, CombinationOvenBlockEntity.SLOT_OUTPUT, 89, 36));
        addSlot(new FluidContainerSlot(container, CombinationOvenBlockEntity.SLOT_CONTAINER, 136, 18));
        addSlot(new OutputSlot(container, CombinationOvenBlockEntity.SLOT_FILLED, 136, 54));
        addPlayerInventorySlots(8, 104);
        addDataSlots(data);
    }

    /** The heat that went into the current item. */
    public int getProgress() {
        return getDataValue(2);
    }

    public int getHeat() {
        return getOption() * CombinationOvenBlockEntity.HEAT_STEP;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
