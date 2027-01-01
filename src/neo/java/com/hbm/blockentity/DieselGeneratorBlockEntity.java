package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.menu.DieselGeneratorMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps.FuelGrade;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

public final class DieselGeneratorBlockEntity extends AbstractEngineBlockEntity {
    public static final int SLOT_COUNT = 3;
    public static final Map<FuelGrade, Double> EFFICIENCY = Map.of(FuelGrade.MEDIUM, 0.5D, FuelGrade.HIGH, 0.75D, FuelGrade.AERO, 0.1D);
    private static final int MAX_POWER = 50_000;

    public DieselGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_DIESEL.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    @Override
    protected Map<FuelGrade, Double> efficiency() {
        return EFFICIENCY;
    }

    @Override
    protected int cylinders() {
        return 1;
    }

    @Override
    protected List<MachinePort> powerPorts() {
        return MachinePort.ALL_SIDES;
    }

    @Override
    protected int soundInterval() {
        return 5;
    }

    @Override
    protected float soundVolume() {
        return 0.5F;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineDiesel");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DieselGeneratorMenu(containerId, inventory, this, menuData);
    }
}
