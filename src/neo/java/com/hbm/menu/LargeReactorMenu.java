package com.hbm.menu;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.blockentity.reactor.LargeReactorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.reactor.ReactorFuelType;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

import org.jetbrains.annotations.Nullable;

public final class LargeReactorMenu extends AbstractReactorMenu {
    private static final int[] CAPACITIES = {LargeReactorBlockEntity.WATER_CAPACITY, LargeReactorBlockEntity.COOLANT_CAPACITY, LargeReactorBlockEntity.STEAM_CAPACITY};
    private static final int LAYERS = 3;
    private static final int FUEL = 4;
    private static final int WASTE = 5;
    private static final int TYPE = 6;
    private static final int NUMBERS = 7;

    public LargeReactorMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(LargeReactorBlockEntity.SLOT_COUNT),
            new SimpleContainerData(AbstractReactorBlockEntity.dataCount(AbstractReactorBlockEntity.TANKS)), LongData.receiving(NUMBERS)
        );
    }

    public LargeReactorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.REACTOR_COMPUTER.get(), containerId, playerInventory, container, LargeReactorBlockEntity.SLOT_COUNT, data, numbers, HbmBlocks.REACTOR_COMPUTER);
        addSlot(new FluidContainerSlot(container, LargeReactorBlockEntity.SLOT_WATER_IN, 6, 60));
        addSlot(new OutputSlot(container, LargeReactorBlockEntity.SLOT_WATER_OUT, 6, 78));
        addSlot(new FluidContainerSlot(container, LargeReactorBlockEntity.SLOT_COOLANT_IN, 24, 60));
        addSlot(new OutputSlot(container, LargeReactorBlockEntity.SLOT_COOLANT_OUT, 24, 78));
        addSlot(new FilteredSlot(container, LargeReactorBlockEntity.SLOT_FUEL_IN, 70, 59, stack -> LargeReactorBlockEntity.isFuel(playerInventory.player.level(), stack)));
        addSlot(new OutputSlot(container, LargeReactorBlockEntity.SLOT_FUEL_OUT, 70, 95));
        addSlot(new FilteredSlot(container, LargeReactorBlockEntity.SLOT_CASK_IN, 152, 59, stack -> ReactorFuelType.isCask(playerInventory.player.level().registryAccess(), stack)));
        addSlot(new OutputSlot(container, LargeReactorBlockEntity.SLOT_CASK_OUT, 152, 95));
        addPlayerInventorySlots(8, 140);
        addReactorData();
    }

    /** Players stand at the hatches. */
    @Override
    public boolean stillValid(Player player) {
        return getMenuContainer().stillValid(player);
    }

    @Override
    public int getCapacity(int tank) {
        return CAPACITIES[tank];
    }

    public int getLayers() {
        return Math.max(1, number(LAYERS));
    }

    public int getFuelCapacity() {
        return getLayers() * LargeReactorBlockEntity.FUEL_PER_LAYER;
    }

    public int getFuel() {
        return number(FUEL);
    }

    public int getWaste() {
        return number(WASTE);
    }

    /** Null until the reactor has had fuel for the first time. */
    @Nullable
    public ReactorFuelType getFuelType() {
        int id = number(TYPE) - 1;
        return id < 0 ? null : playerInventory.player.level().registryAccess().registryOrThrow(ReactorFuelType.REGISTRY).byId(id);
    }
}
