package com.hbm.menu;

import com.hbm.blockentity.BlastFurnaceBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BlastFurnaceMenu extends AbstractMachineMenu {
    public BlastFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(BlastFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(BlastFurnaceBlockEntity.DATA_COUNT));
    }

    public BlastFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_DIFURNACE.get(), containerId, playerInventory, container,
            BlastFurnaceBlockEntity.SLOT_COUNT, data, BlastFurnaceBlockEntity.DATA_COUNT
        );
        addSlot(new Slot(container, BlastFurnaceBlockEntity.SLOT_FIRST, 80, 18));
        addSlot(new Slot(container, BlastFurnaceBlockEntity.SLOT_SECOND, 80, 54));
        addSlot(new FilteredSlot(container, BlastFurnaceBlockEntity.SLOT_FUEL, 8, 36, stack -> HbmDataMaps.blastFurnaceFuel(stack) > 0));
        addSlot(new OutputSlot(container, BlastFurnaceBlockEntity.SLOT_OUTPUT, 134, 36));
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return isMachineStillValid(player, HbmBlocks.MACHINE_DIFURNACE.get());
    }

    /** Coal is both fuel and ingredient: it tops up the fuel first and then goes to the inputs. */
    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        if (HbmDataMaps.blastFurnaceFuel(stack) > 0 && moveToSingleSlot(stack, BlastFurnaceBlockEntity.SLOT_FUEL)) {
            return true;
        }
        return moveToRange(stack, BlastFurnaceBlockEntity.SLOT_FIRST, BlastFurnaceBlockEntity.SLOT_FUEL);
    }

    public int getFuelScaled(int pixels) {
        return getScaledData(0, pixels, BlastFurnaceBlockEntity.MAX_FUEL);
    }

    public int getProgressScaled(int pixels) {
        return getScaledData(1, pixels, BlastFurnaceBlockEntity.MAX_PROGRESS);
    }

    public boolean isActive() {
        return getDataValue(2) != 0;
    }
}
