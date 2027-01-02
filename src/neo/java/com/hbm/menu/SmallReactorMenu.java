package com.hbm.menu;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.blockentity.reactor.SmallReactorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.reactor.FuelRod;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public final class SmallReactorMenu extends AbstractReactorMenu {
    private static final int[][] RODS = {{95, 22}, {131, 22}, {77, 40}, {113, 40}, {149, 40}, {95, 58}, {131, 58}, {77, 76}, {113, 76}, {149, 76}, {95, 94}, {131, 94}};
    private static final int[] CAPACITIES = {SmallReactorBlockEntity.WATER_CAPACITY, SmallReactorBlockEntity.COOLANT_CAPACITY, SmallReactorBlockEntity.STEAM_CAPACITY};
    private static final int NUMBERS = 3;

    public SmallReactorMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(SmallReactorBlockEntity.SLOT_COUNT),
            new SimpleContainerData(AbstractReactorBlockEntity.dataCount(AbstractReactorBlockEntity.TANKS)), LongData.receiving(NUMBERS)
        );
    }

    public SmallReactorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.MACHINE_REACTOR_SMALL.get(), containerId, playerInventory, container, SmallReactorBlockEntity.SLOT_COUNT, data, numbers, HbmBlocks.MACHINE_REACTOR_SMALL);
        for (int slot = 0; slot < RODS.length; slot++) {
            addSlot(new FilteredSlot(container, slot, RODS[slot][0], RODS[slot][1], stack -> FuelRod.of(stack) != null));
        }
        addSlot(new FluidContainerSlot(container, SmallReactorBlockEntity.SLOT_WATER_IN, 6, 60));
        addSlot(new OutputSlot(container, SmallReactorBlockEntity.SLOT_WATER_OUT, 6, 78));
        addSlot(new FluidContainerSlot(container, SmallReactorBlockEntity.SLOT_COOLANT_IN, 24, 60));
        addSlot(new OutputSlot(container, SmallReactorBlockEntity.SLOT_COOLANT_OUT, 24, 78));
        addPlayerInventorySlots(8, 140);
        addReactorData();
    }

    @Override
    public int getCapacity(int tank) {
        return CAPACITIES[tank];
    }
}
