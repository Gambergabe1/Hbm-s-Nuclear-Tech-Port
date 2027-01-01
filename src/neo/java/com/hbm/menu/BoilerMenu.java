package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractBoilerBlockEntity;
import com.hbm.blockentity.BoilerBlockEntity;
import com.hbm.blockentity.ElectricBoilerBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.FuelSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public final class BoilerMenu extends AbstractPoweredMachineMenu {
    public enum Kind {
        FUEL(BoilerBlockEntity.TANK_CAPACITY, BoilerBlockEntity.MAX_HEAT),
        ELECTRIC(ElectricBoilerBlockEntity.TANK_CAPACITY, ElectricBoilerBlockEntity.MAX_HEAT);

        public final int tankCapacity;
        /** In degrees. */
        public final int maxTemperature;

        Kind(int tankCapacity, int maxHeat) {
            this.tankCapacity = tankCapacity;
            this.maxTemperature = maxHeat / 100;
        }

        private MenuType<?> type() {
            return this == ELECTRIC ? HbmMenuTypes.MACHINE_BOILER_ELECTRIC.get() : HbmMenuTypes.MACHINE_BOILER.get();
        }

        private Supplier<? extends Block> block() {
            return this == ELECTRIC ? HbmBlocks.MACHINE_BOILER_ELECTRIC : HbmBlocks.MACHINE_BOILER;
        }

        private Slot heatingSlot(Container container) {
            return this == ELECTRIC
                ? new FilteredSlot(container, AbstractBoilerBlockEntity.SLOT_HEATING, 80, 53, HbmEnergyHelper::canDischargeIntoMachine)
                : new FuelSlot(container, AbstractBoilerBlockEntity.SLOT_HEATING, 80, 53, RecipeType.SMELTING);
        }
    }

    private final Kind kind;

    public BoilerMenu(Kind kind, int containerId, Inventory playerInventory) {
        this(kind, containerId, playerInventory, new SimpleContainer(AbstractBoilerBlockEntity.SLOT_COUNT), new SimpleContainerData(AbstractBoilerBlockEntity.dataCount(2)));
    }

    public BoilerMenu(Kind kind, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(kind.type(), containerId, playerInventory, container, AbstractBoilerBlockEntity.SLOT_COUNT, data, 2, kind.block());
        this.kind = kind;
        addSlot(kind.heatingSlot(container));
        addSlot(new FluidContainerSlot(container, AbstractBoilerBlockEntity.SLOT_DRAIN, 26, 17));
        addSlot(new OutputSlot(container, AbstractBoilerBlockEntity.SLOT_DRAINED, 26, 53));
        addSlot(new FluidContainerSlot(container, AbstractBoilerBlockEntity.SLOT_FILL, 134, 17));
        addSlot(new OutputSlot(container, AbstractBoilerBlockEntity.SLOT_FILLED, 134, 53));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public Kind getKind() {
        return kind;
    }

    public int getTemperature() {
        return getOption();
    }

    /** How long the fuel still burns, in ticks. */
    public int getBurnTime() {
        return getDataValue(2) & 0xFFFF;
    }

    public boolean isHeating() {
        return getDataValue(4) != 0;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
