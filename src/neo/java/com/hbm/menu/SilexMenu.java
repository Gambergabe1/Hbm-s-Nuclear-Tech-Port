package com.hbm.menu;

import com.hbm.blockentity.SilexBlockEntity;
import com.hbm.machine.Wavelength;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SilexMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_DISCARD = 0;
    private static final int EXTRA_DATA = SilexBlockEntity.dataCount(1);

    public SilexMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SilexBlockEntity.SLOT_COUNT), new SimpleContainerData(EXTRA_DATA + SilexBlockEntity.EXTRA_DATA_COUNT));
    }

    public SilexMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_SILEX.get(), containerId, playerInventory, container, SilexBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_SILEX);
        addSlot(new FilteredSlot(container, SilexBlockEntity.SLOT_INPUT, 80, 12, stack -> SilexBlockEntity.isIngredient(playerInventory.player.level(), stack)));
        addSlot(new FluidContainerSlot(container, SilexBlockEntity.SLOT_CONTAINER, 8, 24));
        addSlot(new OutputSlot(container, SilexBlockEntity.SLOT_CONTAINER_EMPTIED, 44, 24));
        addSlot(new OutputSlot(container, SilexBlockEntity.SLOT_RESULT, 116, 90));
        for (int i = 0; i < SilexBlockEntity.SLOT_COUNT - SilexBlockEntity.OUTPUT_START; i++) {
            addSlot(new OutputSlot(container, SilexBlockEntity.OUTPUT_START + i, 134 + 18 * (i % 2), 72 + 18 * (i / 2)));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public int getSolution() {
        return getDataValue(EXTRA_DATA);
    }

    /** What the solution was made from. */
    public Component getSolutionName() {
        Item item = BuiltInRegistries.ITEM.byId(getDataValue(EXTRA_DATA + 1));
        return item != Items.AIR
            ? item.getDescription()
            : BuiltInRegistries.FLUID.byId(getDataValue(EXTRA_DATA + 2)).getFluidType().getDescription();
    }

    public Wavelength getLaser() {
        return Wavelength.byIndex(getDataValue(EXTRA_DATA + 3));
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_DISCARD && getMenuContainer() instanceof SilexBlockEntity silex) {
            silex.discardSolution();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
