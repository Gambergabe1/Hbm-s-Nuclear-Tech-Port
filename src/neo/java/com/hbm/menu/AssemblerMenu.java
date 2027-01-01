package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class AssemblerMenu extends AbstractMachineMenu {
    public AssemblerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(AssemblerBlockEntity.SLOT_COUNT), new SimpleContainerData(AssemblerBlockEntity.DATA_COUNT));
    }

    public AssemblerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_ASSEMBLER.get(), containerId, playerInventory, container,
            AssemblerBlockEntity.SLOT_COUNT, data, AssemblerBlockEntity.DATA_COUNT
        );
        addSlot(new FilteredSlot(container, AssemblerBlockEntity.SLOT_BATTERY, 80, 18, stack -> container.canPlaceItem(AssemblerBlockEntity.SLOT_BATTERY, stack)));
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
    public boolean stillValid(Player player) {
        return isMachineStillValid(player, HbmBlocks.MACHINE_ASSEMBLER.get());
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        if (stack.getItem() instanceof AssemblyTemplateItem) {
            return moveToSingleSlot(stack, AssemblerBlockEntity.SLOT_TEMPLATE);
        }
        if (AssemblerBlockEntity.isUpgrade(stack) && moveToRange(stack, AssemblerBlockEntity.UPGRADE_START, AssemblerBlockEntity.UPGRADE_END)) {
            return true;
        }
        if (HbmEnergyHelper.canDischargeIntoMachine(stack) && moveToSingleSlot(stack, AssemblerBlockEntity.SLOT_BATTERY)) {
            return true;
        }
        return moveToRange(stack, AssemblerBlockEntity.INPUT_START, AssemblerBlockEntity.INPUT_END);
    }

    public int getPower() {
        return (getDataValue(0) & 0xFFFF) | getDataValue(1) << 16;
    }

    public int getProgressScaled(int pixels) {
        return getDataValue(4) == 0 ? 0 : getDataValue(2) * pixels / Math.max(1, getDataValue(3));
    }

    public boolean hasTemplate() {
        return getMenuContainer().getItem(AssemblerBlockEntity.SLOT_TEMPLATE).getItem() instanceof AssemblyTemplateItem;
    }
}
