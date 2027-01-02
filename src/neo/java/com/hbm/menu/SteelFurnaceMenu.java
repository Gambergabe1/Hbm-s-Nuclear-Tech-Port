package com.hbm.menu;

import com.hbm.blockentity.furnace.SteelFurnaceBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class SteelFurnaceMenu extends AbstractPoweredMachineMenu {
    private final ContainerData laneData;

    public SteelFurnaceMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(SteelFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(SteelFurnaceBlockEntity.dataCount(0)),
            new SimpleContainerData(SteelFurnaceBlockEntity.LANE_DATA_COUNT)
        );
    }

    public SteelFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, ContainerData laneData) {
        super(HbmMenuTypes.FURNACE_STEEL.get(), containerId, playerInventory, container, SteelFurnaceBlockEntity.SLOT_COUNT, data, 0, HbmBlocks.FURNACE_STEEL);
        this.laneData = laneData;
        for (int lane = 0; lane < SteelFurnaceBlockEntity.LANES; lane++) {
            addSlot(new FilteredSlot(container, lane, 35, 17 + lane * 18, stack -> Smelting.canSmelt(playerInventory.player.level(), stack)));
        }
        for (int lane = 0; lane < SteelFurnaceBlockEntity.LANES; lane++) {
            addSlot(new OutputSlot(container, SteelFurnaceBlockEntity.LANES + lane, 125, 17 + lane * 18));
        }
        addPlayerInventorySlots(8, 84);
        addDataSlots(data);
        addDataSlots(laneData);
    }

    public int getHeat() {
        return getOption() * SteelFurnaceBlockEntity.HEAT_STEP;
    }

    /** In percent. */
    public int getLaneProgress(int lane) {
        return laneData.get(lane);
    }

    /** In percent; the lane gives an extra result at 100. */
    public int getLaneBonus(int lane) {
        return laneData.get(SteelFurnaceBlockEntity.LANES + lane);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
