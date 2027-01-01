package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractTurbineBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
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

public final class TurbineMenu extends AbstractPoweredMachineMenu {
    public enum Kind {
        SMALL(64_000, 128_000),
        LARGE(512_000, 10_240_000);

        public final int inputCapacity;
        public final int outputCapacity;

        Kind(int inputCapacity, int outputCapacity) {
            this.inputCapacity = inputCapacity;
            this.outputCapacity = outputCapacity;
        }

        private MenuType<?> type() {
            return this == LARGE ? HbmMenuTypes.MACHINE_LARGE_TURBINE.get() : HbmMenuTypes.MACHINE_TURBINE.get();
        }

        private Supplier<? extends Block> block() {
            return this == LARGE ? HbmBlocks.MACHINE_LARGE_TURBINE : HbmBlocks.MACHINE_TURBINE;
        }
    }

    private final Kind kind;

    public TurbineMenu(Kind kind, int containerId, Inventory playerInventory) {
        this(kind, containerId, playerInventory, new SimpleContainer(AbstractTurbineBlockEntity.SLOT_COUNT), new SimpleContainerData(AbstractTurbineBlockEntity.dataCount(2)));
    }

    public TurbineMenu(Kind kind, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(kind.type(), containerId, playerInventory, container, AbstractTurbineBlockEntity.SLOT_COUNT, data, 2, kind.block());
        this.kind = kind;
        addSlot(new FilteredSlot(container, AbstractTurbineBlockEntity.SLOT_BATTERY, 98, 53, stack -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0));
        addSlot(new FluidContainerSlot(container, AbstractTurbineBlockEntity.SLOT_DRAIN, 44, 17));
        addSlot(new OutputSlot(container, AbstractTurbineBlockEntity.SLOT_DRAINED, 44, 53));
        addSlot(new FluidContainerSlot(container, AbstractTurbineBlockEntity.SLOT_FILL, 152, 17));
        addSlot(new OutputSlot(container, AbstractTurbineBlockEntity.SLOT_FILLED, 152, 53));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
