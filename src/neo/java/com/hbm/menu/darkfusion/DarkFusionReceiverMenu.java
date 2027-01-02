package com.hbm.menu.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionReceiverBlockEntity;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.menu.LongData;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DarkFusionReceiverMenu extends AbstractPoweredMachineMenu {
    private final LongData numbers;

    public DarkFusionReceiverMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(DarkFusionReceiverBlockEntity.dataCount(1)), LongData.receiving(1));
    }

    public DarkFusionReceiverMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.DFC_RECEIVER.get(), containerId, playerInventory, container, 0, data, 1, HbmBlocks.DFC_RECEIVER);
        this.numbers = numbers;
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    public long getSparks() {
        return numbers.getLong(0);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
