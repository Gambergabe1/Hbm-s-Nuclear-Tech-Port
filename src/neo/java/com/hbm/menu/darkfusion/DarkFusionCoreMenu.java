package com.hbm.menu.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionCoreBlockEntity;
import com.hbm.darkfusion.DarkFusionCatalyst;
import com.hbm.darkfusion.DarkFusionCore;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.menu.LongData;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DarkFusionCoreMenu extends AbstractPoweredMachineMenu {
    private final LongData numbers;

    public DarkFusionCoreMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(DarkFusionCoreBlockEntity.SLOT_COUNT), new SimpleContainerData(DarkFusionCoreBlockEntity.dataCount(2)), LongData.receiving(3));
    }

    public DarkFusionCoreMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.DFC_CORE.get(), containerId, playerInventory, container, DarkFusionCoreBlockEntity.SLOT_COUNT, data, 2, HbmBlocks.DFC_CORE);
        this.numbers = numbers;
        addSlot(new FilteredSlot(container, DarkFusionCoreBlockEntity.SLOT_FIRST_CATALYST, 80, 7, stack -> DarkFusionCatalyst.of(stack) != null));
        addSlot(new FilteredSlot(container, DarkFusionCoreBlockEntity.SLOT_CORE, 80, 39, stack -> DarkFusionCore.of(stack) != null));
        addSlot(new FilteredSlot(container, DarkFusionCoreBlockEntity.SLOT_SECOND_CATALYST, 80, 71, stack -> DarkFusionCatalyst.of(stack) != null));
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    public int getHeat() {
        return (int) numbers.getLong(0);
    }

    public int getField() {
        return (int) numbers.getLong(1);
    }

    /** Zero without two catalysts. */
    public int getColor() {
        return (int) numbers.getLong(2);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
