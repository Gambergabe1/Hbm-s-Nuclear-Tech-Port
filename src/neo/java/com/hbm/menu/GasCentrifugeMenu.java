package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.GasCentrifugeBlockEntity;
import com.hbm.machine.MachineUpgrades;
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
import net.minecraft.world.item.ItemStack;

public final class GasCentrifugeMenu extends AbstractPoweredMachineMenu {
    public GasCentrifugeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(GasCentrifugeBlockEntity.SLOT_COUNT), new SimpleContainerData(GasCentrifugeBlockEntity.dataCount(1)));
    }

    public GasCentrifugeMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_GASCENT.get(), containerId, playerInventory, container, GasCentrifugeBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_GASCENT);
        addSlot(new FilteredSlot(container, GasCentrifugeBlockEntity.SLOT_BATTERY, 152, 71, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, GasCentrifugeBlockEntity.SLOT_ENRICHING_UPGRADE, 87, 15, stack -> stack.is(HbmItems.UPGRADE_GC_SPEED.get())));
        addSlot(new FilteredSlot(container, GasCentrifugeBlockEntity.SLOT_UPGRADE, 109, 15, MachineUpgrades::isUpgrade));
        addSlot(new FluidContainerSlot(container, GasCentrifugeBlockEntity.SLOT_DRAIN, 10, 16));
        addSlot(new OutputSlot(container, GasCentrifugeBlockEntity.SLOT_DRAINED, 10, 65));
        for (int i = 0; i < 4; i++) {
            addSlot(new OutputSlot(container, GasCentrifugeBlockEntity.OUTPUT_START + i, 89 + i % 2 * 18, 53 + i / 2 * 18));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        for (int slot = 0; slot < GasCentrifugeBlockEntity.SLOT_COUNT; slot++) {
            if (slots.get(slot).mayPlace(stack)) {
                return moveToSingleSlot(stack, slot);
            }
        }
        return moveWithinPlayerInventory(stack, index);
    }
}
