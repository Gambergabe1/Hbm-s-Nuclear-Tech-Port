package com.hbm.menu;

import com.hbm.blockentity.FrackingTowerBlockEntity;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public final class FrackingTowerMenu extends OilDrillMenu {
    private static final int TANKS = 3;

    public FrackingTowerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(FrackingTowerBlockEntity.TOWER_SLOT_COUNT), new SimpleContainerData(FrackingTowerBlockEntity.dataCount(TANKS)));
    }

    public FrackingTowerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_FRACKING_TOWER.get(), containerId, playerInventory, container, FrackingTowerBlockEntity.TOWER_SLOT_COUNT, data,
            TANKS, 81, HbmBlocks.MACHINE_FRACKING_TOWER
        );
    }
}
