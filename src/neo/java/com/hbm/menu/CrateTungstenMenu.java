package com.hbm.menu;

import com.hbm.blockentity.TungstenCrateBlockEntity;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;

public final class CrateTungstenMenu extends AbstractGridStorageMenu {
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;

    private final LongData sparks;

    public CrateTungstenMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(TungstenCrateBlockEntity.SLOT_COUNT), LongData.receiving(1));
    }

    public CrateTungstenMenu(int containerId, Inventory playerInventory, Container container, LongData sparks) {
        super(HbmMenuTypes.CRATE_TUNGSTEN.get(), containerId, playerInventory, container, COLUMNS, ROWS, 8, 18, 8, 86);
        this.sparks = sparks;
        addDataSlots(sparks);
    }

    /** What hits the crate at the moment. */
    public long getSparks() {
        return sparks.getLong(0);
    }
}
