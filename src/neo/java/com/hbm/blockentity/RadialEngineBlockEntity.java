package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.menu.RadialEngineMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps.FuelGrade;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/** Runs on three to nine pistons and only hands its power to the block below. */
public final class RadialEngineBlockEntity extends AbstractEngineBlockEntity {
    public static final int FIRST_PISTON_SLOT = 3;
    public static final int MAX_PISTONS = 9;
    public static final int MIN_PISTONS = 3;
    public static final int SLOT_COUNT = FIRST_PISTON_SLOT + MAX_PISTONS;
    public static final Map<FuelGrade, Double> EFFICIENCY = Map.of(FuelGrade.LOW, 0.75D, FuelGrade.MEDIUM, 0.5D, FuelGrade.HIGH, 0.25D, FuelGrade.AERO, 0.0D);
    private static final int MAX_POWER = 250_000;
    private static final List<MachinePort> POWER_PORTS = List.of(new MachinePort(0, -1, 0, Direction.DOWN));

    private int pistons;

    public RadialEngineBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_SELENIUM.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    public int getPistons() {
        return pistons;
    }

    @Override
    public void serverTick() {
        int count = (int) items.subList(FIRST_PISTON_SLOT, SLOT_COUNT).stream().filter(stack -> stack.is(HbmItems.PISTON_SELENIUM.get())).count();
        if (count != pistons) {
            pistons = count;
            syncToClients();
        }
        super.serverTick();
    }

    @Override
    protected Map<FuelGrade, Double> efficiency() {
        return EFFICIENCY;
    }

    @Override
    protected int cylinders() {
        return pistons < MIN_PISTONS ? 0 : pistons;
    }

    @Override
    protected List<MachinePort> powerPorts() {
        return POWER_PORTS;
    }

    @Override
    protected int soundInterval() {
        return 3;
    }

    @Override
    protected float soundVolume() {
        return 1.0F;
    }

    @Override
    protected int option() {
        return pistons;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= FIRST_PISTON_SLOT ? stack.is(HbmItems.PISTON_SELENIUM.get()) : super.canPlaceItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineSelenium");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RadialEngineMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("pistons", pistons);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        pistons = tag.getInt("pistons");
    }
}
