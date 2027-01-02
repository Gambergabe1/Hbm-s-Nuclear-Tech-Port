package com.hbm.menu.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionInjectorBlockEntity;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DarkFusionInjectorMenu extends AbstractPoweredMachineMenu {
    public DarkFusionInjectorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(DarkFusionInjectorBlockEntity.dataCount(2)));
    }

    public DarkFusionInjectorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.DFC_INJECTOR.get(), containerId, playerInventory, container, 0, data, 2, HbmBlocks.DFC_INJECTOR);
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
