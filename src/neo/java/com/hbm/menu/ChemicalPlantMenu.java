package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.ChemicalPlantBlockEntity;
import com.hbm.item.machine.ChemistryTemplateItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;

public final class ChemicalPlantMenu extends AbstractPoweredMachineMenu {
    public ChemicalPlantMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(ChemicalPlantBlockEntity.SLOT_COUNT),
            new SimpleContainerData(ChemicalPlantBlockEntity.dataCount(ChemicalPlantBlockEntity.TANKS))
        );
    }

    public ChemicalPlantMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_CHEMPLANT.get(), containerId, playerInventory, container,
            ChemicalPlantBlockEntity.SLOT_COUNT, data, ChemicalPlantBlockEntity.TANKS, HbmBlocks.MACHINE_CHEMPLANT
        );
        addSlot(new FilteredSlot(container, ChemicalPlantBlockEntity.SLOT_BATTERY, 80, 18,
            stack -> HbmEnergyHelper.canDischargeIntoMachine(stack) || stack.is(HbmItems.METEORITE_SWORD_MACHINED.get())));
        for (int i = 0; i < 3; i++) {
            addSlot(new FilteredSlot(container, ChemicalPlantBlockEntity.UPGRADE_START + i, 116, 18 + i * 18, ChemicalPlantBlockEntity::isUpgrade));
        }
        addSlot(new FilteredSlot(container, ChemicalPlantBlockEntity.SLOT_TEMPLATE, 80, 54, stack -> stack.getItem() instanceof ChemistryTemplateItem));
        for (int i = 0; i < 4; i++) {
            addSlot(new OutputSlot(container, ChemicalPlantBlockEntity.OUTPUT_START + i, 134 + i % 2 * 18, 90 + i / 2 * 18));
        }
        addContainerSlots(container, ChemicalPlantBlockEntity.FILL_START, ChemicalPlantBlockEntity.FILLED_START, 134);
        for (int i = 0; i < 4; i++) {
            addSlot(new Slot(container, ChemicalPlantBlockEntity.INPUT_START + i, 8 + i % 2 * 18, 90 + i / 2 * 18));
        }
        addContainerSlots(container, ChemicalPlantBlockEntity.DRAIN_START, ChemicalPlantBlockEntity.DRAINED_START, 8);
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    private void addContainerSlots(Container container, int firstInput, int firstOutput, int x) {
        for (int i = 0; i < 2; i++) {
            addSlot(new FluidContainerSlot(container, firstInput + i, x + i * 18, 54));
        }
        for (int i = 0; i < 2; i++) {
            addSlot(new OutputSlot(container, firstOutput + i, x + i * 18, 72));
        }
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        if (stack.getItem() instanceof ChemistryTemplateItem) {
            return moveToSingleSlot(stack, ChemicalPlantBlockEntity.SLOT_TEMPLATE);
        }
        if (ChemicalPlantBlockEntity.isUpgrade(stack) && moveToRange(stack, ChemicalPlantBlockEntity.UPGRADE_START, ChemicalPlantBlockEntity.UPGRADE_END)) {
            return true;
        }
        if (moveToBatterySlot(stack)) {
            return true;
        }
        if (FluidContainerSlot.hasFluidHandler(stack)) {
            return FluidUtil.getFluidContained(stack).isPresent()
                ? moveToRange(stack, ChemicalPlantBlockEntity.DRAIN_START, ChemicalPlantBlockEntity.DRAINED_START)
                : moveToRange(stack, ChemicalPlantBlockEntity.FILL_START, ChemicalPlantBlockEntity.FILLED_START);
        }
        return moveToRange(stack, ChemicalPlantBlockEntity.INPUT_START, ChemicalPlantBlockEntity.INPUT_END);
    }

    public boolean hasTemplate() {
        return getMenuContainer().getItem(ChemicalPlantBlockEntity.SLOT_TEMPLATE).getItem() instanceof ChemistryTemplateItem;
    }
}
