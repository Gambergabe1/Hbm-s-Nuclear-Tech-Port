package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.FusionReactorBlockEntity;
import com.hbm.fusion.FusionShield;
import com.hbm.menu.slot.FilteredSlot;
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

public final class FusionReactorMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_TOGGLE = 0;
    private static final int TANKS = 3;

    public FusionReactorMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(FusionReactorBlockEntity.SLOT_COUNT),
            new SimpleContainerData(FusionReactorBlockEntity.dataCount(TANKS))
        );
    }

    public FusionReactorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.ITER.get(), containerId, playerInventory, container, FusionReactorBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.ITER);
        addSlot(new FilteredSlot(container, FusionReactorBlockEntity.SLOT_BATTERY, 107, 108, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(
            container, FusionReactorBlockEntity.SLOT_BREED_INPUT, 26, 18,
            stack -> FusionReactorBlockEntity.findBreeding(playerInventory.player.level(), stack) != null
        ));
        addSlot(new OutputSlot(container, FusionReactorBlockEntity.SLOT_BREED_OUTPUT, 62, 18));
        addSlot(new FilteredSlot(container, FusionReactorBlockEntity.SLOT_SHIELD, 98, 18, stack -> FusionShield.of(stack) != null));
        addSlot(new OutputSlot(container, FusionReactorBlockEntity.SLOT_BYPRODUCT, 134, 18));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public boolean isOn() {
        return (getOption() & FusionReactorBlockEntity.FLAG_ON) != 0;
    }

    public boolean areMagnetsOn() {
        return getDataValue(4) != 0;
    }

    /** Whether the blanket can take the plasma that is in the torus. */
    public boolean isShielded() {
        return (getOption() & FusionReactorBlockEntity.FLAG_SHIELDED) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_TOGGLE && getMenuContainer() instanceof FusionReactorBlockEntity reactor) {
            reactor.toggle();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
