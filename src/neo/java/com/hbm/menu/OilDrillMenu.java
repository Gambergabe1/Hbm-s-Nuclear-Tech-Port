package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractOilDrillBlockEntity;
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
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/** For the derrick and the pumpjack. */
public class OilDrillMenu extends AbstractPoweredMachineMenu {
    public OilDrillMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(AbstractOilDrillBlockEntity.SLOT_COUNT), new SimpleContainerData(AbstractOilDrillBlockEntity.dataCount(2)));
    }

    public OilDrillMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        this(HbmMenuTypes.OIL_DRILL.get(), containerId, playerInventory, container, AbstractOilDrillBlockEntity.SLOT_COUNT, data, 2, 90, HbmBlocks.MACHINE_WELL, HbmBlocks.MACHINE_PUMPJACK);
    }

    /** Slots from {@link AbstractOilDrillBlockEntity#SLOT_COUNT} on are for upgrades. */
    @SafeVarargs
    protected OilDrillMenu(
        MenuType<?> type, int containerId, Inventory playerInventory, Container container, int slotCount, ContainerData data,
        int tanks, int igniterY, Supplier<? extends Block>... blocks
    ) {
        super(type, containerId, playerInventory, container, slotCount, data, tanks, blocks);
        addSlot(new FilteredSlot(container, AbstractOilDrillBlockEntity.SLOT_BATTERY, 44, 54, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FluidContainerSlot(container, AbstractOilDrillBlockEntity.SLOT_OIL_CONTAINER, 134, 18));
        addSlot(new OutputSlot(container, AbstractOilDrillBlockEntity.SLOT_OIL_FILLED, 134, 54));
        addSlot(new FluidContainerSlot(container, AbstractOilDrillBlockEntity.SLOT_GAS_CONTAINER, 134, 72));
        addSlot(new OutputSlot(container, AbstractOilDrillBlockEntity.SLOT_GAS_FILLED, 134, 108));
        addSlot(new FilteredSlot(container, AbstractOilDrillBlockEntity.SLOT_IGNITER, 8, igniterY, stack -> stack.is(HbmItems.FUSE.get())));
        for (int slot = AbstractOilDrillBlockEntity.SLOT_COUNT; slot < slotCount; slot++) {
            addSlot(new FilteredSlot(container, slot, 8 + 18 * (slot - AbstractOilDrillBlockEntity.SLOT_COUNT), 108, MachineUpgrades::isUpgrade));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    /** 0 while the drill works, 1 if something stops it and 2 once it is done. */
    public final int getStatus() {
        return getOption() & 3;
    }

    /** 0 if there is no gas, 1 if there is and 2 if it is being burned. */
    public final int getGasStatus() {
        return getOption() >> 2;
    }

    @Override
    protected final boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
