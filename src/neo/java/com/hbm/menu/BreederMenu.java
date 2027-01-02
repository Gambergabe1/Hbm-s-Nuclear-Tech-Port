package com.hbm.menu;

import com.hbm.blockentity.BreederBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class BreederMenu extends AbstractMachineMenu {
    public BreederMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(BreederBlockEntity.SLOT_COUNT), new SimpleContainerData(BreederBlockEntity.BREEDER_DATA_COUNT));
    }

    public BreederMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_REACTOR.get(), containerId, playerInventory, container, BreederBlockEntity.SLOT_COUNT,
            data, BreederBlockEntity.BREEDER_DATA_COUNT
        );
        addSlot(new FilteredSlot(container, BreederBlockEntity.SLOT_FUEL, 56, 53, stack -> HbmDataMaps.breederFuel(stack) != null));
        addSlot(new FilteredSlot(
            container, BreederBlockEntity.SLOT_INPUT, 56, 17,
            stack -> ConversionRecipe.isIngredient(playerInventory.player.level(), ConversionRecipe.Kind.BREEDING, stack)
        ));
        addSlot(new OutputSlot(container, BreederBlockEntity.SLOT_OUTPUT, 116, 35));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public int getProgressScaled(int pixels) {
        return Math.min(pixels, getScaledData(0, pixels, BreederBlockEntity.DURATION));
    }

    public int getHeat() {
        return getDataValue(1);
    }

    public int getOperations() {
        return getDataValue(2);
    }

    @Override
    public boolean stillValid(Player player) {
        return isMachineStillValid(player, HbmBlocks.MACHINE_REACTOR.get());
    }

    /** Most fuels can be bred as well. */
    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return slots.get(BreederBlockEntity.SLOT_INPUT).mayPlace(stack) && moveToSingleSlot(stack, BreederBlockEntity.SLOT_INPUT)
            || slots.get(BreederBlockEntity.SLOT_FUEL).mayPlace(stack) && moveToSingleSlot(stack, BreederBlockEntity.SLOT_FUEL)
            || moveWithinPlayerInventory(stack, index);
    }
}
