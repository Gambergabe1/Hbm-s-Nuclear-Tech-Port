package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.TransmutatorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class TransmutatorMenu extends AbstractPoweredMachineMenu {
    public TransmutatorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(TransmutatorBlockEntity.SLOT_COUNT), new SimpleContainerData(TransmutatorBlockEntity.dataCount(0)));
    }

    public TransmutatorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_TRANSMUTATOR.get(), containerId, playerInventory, container, TransmutatorBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_TRANSMUTATOR);
        addSlot(new FilteredSlot(container, TransmutatorBlockEntity.SLOT_BATTERY, 8, 108, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(
            container, TransmutatorBlockEntity.SLOT_INPUT, 44, 63,
            stack -> ConversionRecipe.isIngredient(playerInventory.player.level(), ConversionRecipe.Kind.TRANSMUTING, stack)
        ));
        addSlot(new OutputSlot(container, TransmutatorBlockEntity.SLOT_OUTPUT, 134, 63));
        addSlot(new FilteredSlot(container, TransmutatorBlockEntity.SLOT_COIL, 26, 18, TransmutatorBlockEntity::isCoil));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
