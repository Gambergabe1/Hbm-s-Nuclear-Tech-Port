package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.menu.slot.FilteredSlot;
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

public final class AssemblerMenu extends AbstractPoweredMachineMenu {
    public AssemblerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(AssemblerBlockEntity.SLOT_COUNT), new SimpleContainerData(AssemblerBlockEntity.DATA_COUNT));
    }

    public AssemblerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_ASSEMBLER.get(), containerId, playerInventory, container, AssemblerBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.MACHINE_ASSEMBLER);
        addSlot(new FilteredSlot(container, AssemblerBlockEntity.SLOT_BATTERY, 80, 18,
            stack -> HbmEnergyHelper.canDischargeIntoMachine(stack) || stack.is(HbmItems.METEORITE_SWORD_ALLOYED.get())));
        for (int i = 0; i < 3; i++) {
            addSlot(new FilteredSlot(container, AssemblerBlockEntity.UPGRADE_START + i, 152, 18 + i * 18, AssemblerBlockEntity::isUpgrade));
        }
        addSlot(new FilteredSlot(container, AssemblerBlockEntity.SLOT_TEMPLATE, 80, 54, stack -> stack.getItem() instanceof AssemblyTemplateItem));
        addSlot(new OutputSlot(container, AssemblerBlockEntity.SLOT_OUTPUT, 134, 90));
        for (int i = 0; i < AssemblerBlockEntity.INPUT_END - AssemblerBlockEntity.INPUT_START; i++) {
            addSlot(new Slot(container, AssemblerBlockEntity.INPUT_START + i, 8 + i % 2 * 18, 18 + i / 2 * 18));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        if (stack.getItem() instanceof AssemblyTemplateItem) {
            return moveToSingleSlot(stack, AssemblerBlockEntity.SLOT_TEMPLATE);
        }
        if (AssemblerBlockEntity.isUpgrade(stack) && moveToRange(stack, AssemblerBlockEntity.UPGRADE_START, AssemblerBlockEntity.UPGRADE_END)) {
            return true;
        }
        return moveToBatterySlot(stack) || moveToRange(stack, AssemblerBlockEntity.INPUT_START, AssemblerBlockEntity.INPUT_END);
    }

    public boolean hasTemplate() {
        return getMenuContainer().getItem(AssemblerBlockEntity.SLOT_TEMPLATE).getItem() instanceof AssemblyTemplateItem;
    }
}
