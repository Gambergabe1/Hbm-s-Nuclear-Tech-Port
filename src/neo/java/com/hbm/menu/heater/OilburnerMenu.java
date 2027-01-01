package com.hbm.menu.heater;

import com.hbm.blockentity.heater.OilburnerBlockEntity;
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
import net.neoforged.neoforge.fluids.FluidStack;

public final class OilburnerMenu extends AbstractHeaterMenu {
    public static final int BUTTON_TOGGLE = 0;

    public OilburnerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(OilburnerBlockEntity.SLOT_COUNT), new SimpleContainerData(OilburnerBlockEntity.VALUES * 2));
    }

    public OilburnerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.HEATER_OILBURNER.get(), containerId, playerInventory, container, OilburnerBlockEntity.SLOT_COUNT, data, OilburnerBlockEntity.VALUES, HbmBlocks.HEATER_OILBURNER);
        addSlot(new FluidContainerSlot(container, OilburnerBlockEntity.SLOT_DRAIN, 26, 17));
        addSlot(new OutputSlot(container, OilburnerBlockEntity.SLOT_DRAINED, 26, 53));
        addPlayerInventorySlots(8, 121);
        addDataSlots(data);
    }

    public FluidStack getFluid() {
        return fluid(OilburnerBlockEntity.VALUE_FLUID);
    }

    public int getSetting() {
        return value(OilburnerBlockEntity.VALUE_SETTING);
    }

    public boolean isOn() {
        return value(OilburnerBlockEntity.VALUE_ON) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_TOGGLE) {
            return false;
        }
        if (container instanceof OilburnerBlockEntity burner) {
            burner.toggle();
        }
        return true;
    }
}
