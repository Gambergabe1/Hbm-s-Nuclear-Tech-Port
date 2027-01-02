package com.hbm.menu.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionStabilizerBlockEntity;
import com.hbm.darkfusion.StabilizerLens;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.menu.LongData;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DarkFusionStabilizerMenu extends AbstractPoweredMachineMenu implements WattageSetting {
    private final LongData numbers;

    public DarkFusionStabilizerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(1), new SimpleContainerData(DarkFusionStabilizerBlockEntity.dataCount(0)), LongData.receiving(1));
    }

    public DarkFusionStabilizerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.DFC_STABILIZER.get(), containerId, playerInventory, container, 1, data, 0, HbmBlocks.DFC_STABILIZER);
        this.numbers = numbers;
        addSlot(new FilteredSlot(container, DarkFusionStabilizerBlockEntity.SLOT_LENS, 47, 26, stack -> StabilizerLens.of(stack) != null));
        addPlayerInventorySlots(8, 88);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    /** The charge, which does not fit into the usual value. */
    public long getCharge() {
        return numbers.getLong(0);
    }

    @Override
    public int getWatts() {
        return getOption();
    }

    /** Any other button is the power level. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(getMenuContainer() instanceof DarkFusionStabilizerBlockEntity machine)) {
            return false;
        }
        if (button < 1 || button > DarkFusionStabilizerBlockEntity.MAX_WATTS) {
            return false;
        }
        machine.setWatts(button);
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
