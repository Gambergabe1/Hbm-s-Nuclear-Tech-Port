package com.hbm.menu.heater;

import com.hbm.blockentity.heater.HeatExchangerBlockEntity;
import com.hbm.network.payload.MachineSettingPayload;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.neoforged.neoforge.fluids.FluidStack;

public final class HeatExchangerMenu extends AbstractHeaterMenu implements MachineSettingPayload.Receiver {
    public static final int SETTING_CYCLES = 0;
    public static final int SETTING_DELAY = 1;

    public HeatExchangerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(HeatExchangerBlockEntity.VALUES * 2));
    }

    public HeatExchangerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.HEATER_HEATEX.get(), containerId, playerInventory, container, 0, data, HeatExchangerBlockEntity.VALUES, HbmBlocks.HEATER_HEATEX);
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    public FluidStack getHot() {
        return fluid(HeatExchangerBlockEntity.VALUE_HOT);
    }

    public FluidStack getCold() {
        return fluid(HeatExchangerBlockEntity.VALUE_COLD);
    }

    public int getCycles() {
        return value(HeatExchangerBlockEntity.VALUE_CYCLES);
    }

    public int getDelay() {
        return value(HeatExchangerBlockEntity.VALUE_DELAY);
    }

    @Override
    public void setSetting(int setting, int value) {
        if (container instanceof HeatExchangerBlockEntity heater) {
            if (setting == SETTING_CYCLES) {
                heater.setCycles(value);
            } else if (setting == SETTING_DELAY) {
                heater.setDelay(value);
            }
        }
    }
}
