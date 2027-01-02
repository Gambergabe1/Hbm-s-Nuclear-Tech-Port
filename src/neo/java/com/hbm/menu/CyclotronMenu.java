package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.CyclotronBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CyclotronMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = 0;

    public CyclotronMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CyclotronBlockEntity.SLOT_COUNT), new SimpleContainerData(CyclotronBlockEntity.dataCount(2)));
    }

    public CyclotronMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_CYCLOTRON.get(), containerId, playerInventory, container, CyclotronBlockEntity.SLOT_COUNT, data, 2, HbmBlocks.MACHINE_CYCLOTRON);
        Level level = playerInventory.player.level();
        addSlot(new FilteredSlot(container, CyclotronBlockEntity.SLOT_BATTERY, 62, 108, HbmEnergyHelper::canDischargeIntoMachine));
        for (int lane = 0; lane < CyclotronBlockEntity.LANES; lane++) {
            addSlot(new FilteredSlot(container, CyclotronBlockEntity.BOX_START + lane, 17, 18 + 18 * lane, stack -> CyclotronBlockEntity.isBox(level, stack)));
        }
        for (int lane = 0; lane < CyclotronBlockEntity.LANES; lane++) {
            addSlot(new FilteredSlot(container, CyclotronBlockEntity.TARGET_START + lane, 107, 18 + 18 * lane, stack -> CyclotronBlockEntity.isTarget(level, stack)));
        }
        for (int lane = 0; lane < CyclotronBlockEntity.LANES; lane++) {
            addSlot(new OutputSlot(container, CyclotronBlockEntity.OUTPUT_START + lane, 143, 18 + 18 * lane));
        }
        addSlot(new FluidContainerSlot(container, CyclotronBlockEntity.SLOT_ANTIMATTER_EMPTY, 143, 90));
        addSlot(new OutputSlot(container, CyclotronBlockEntity.SLOT_ANTIMATTER_FILLED, 143, 108));
        addSlot(new FluidContainerSlot(container, CyclotronBlockEntity.SLOT_COOLANT, 62, 72));
        addSlot(new OutputSlot(container, CyclotronBlockEntity.SLOT_COOLANT_EMPTIED, 62, 90));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, CyclotronBlockEntity.UPGRADE_START + i, 17, 90 + 18 * i, CyclotronBlockEntity::isUpgrade));
        }
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public boolean isOn() {
        return getOption() != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_TOGGLE && getMenuContainer() instanceof CyclotronBlockEntity cyclotron) {
            cyclotron.toggle();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
