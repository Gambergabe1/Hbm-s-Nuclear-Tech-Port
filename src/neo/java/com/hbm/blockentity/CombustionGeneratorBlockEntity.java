package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachinePort;
import com.hbm.menu.CombustionGeneratorMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Burns furnace fuel, each piece for half the time it lasts in a furnace, and uses up water. */
public final class CombustionGeneratorBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int SLOT_FUEL = 3;
    public static final int SLOT_COUNT = 4;
    public static final int TANK_CAPACITY = 5_000;
    private static final int MAX_POWER = 100_000;
    private static final int POWER_PER_TICK = 25;

    private final HbmFluidTank water = new HbmFluidTank(TANK_CAPACITY, fluid -> fluid.is(Fluids.WATER)).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(water);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    public CombustionGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_COAL.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        energyStorage.setTransferRates(0, MAX_POWER);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** The progress is the fuel that is left to burn. */
    @Override
    public void serverTick() {
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, water)) {
            setChanged();
        }
        ItemStack fuel = items.get(SLOT_FUEL);
        int burnTime = fuel.getBurnTime(RecipeType.SMELTING) / 2;
        if (progress == 0 && burnTime > 0) {
            progress = burnTime;
            ItemStack remainder = fuel.getCraftingRemainingItem();
            fuel.shrink(1);
            if (fuel.isEmpty()) {
                items.set(SLOT_FUEL, remainder);
            }
        }
        boolean burning = progress > 0;
        if (burning) {
            progress--;
            setChanged();
            if (!water.isEmpty()) {
                water.drain(1, IFluidHandler.FluidAction.EXECUTE);
                energyStorage.setEnergyStored(energyStorage.getEnergyStored() + POWER_PER_TICK);
            }
        }
        setActive(burning);
        setLit(burning);
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, energyStorage);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_DRAINED;
    }

    /** What is left of the fuel, such as an empty bucket, may be taken out too. */
    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAINED || slot == SLOT_FUEL && items.get(slot).getBurnTime(RecipeType.SMELTING) <= 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_FUEL -> stack.getBurnTime(RecipeType.SMELTING) > 0;
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineCoal");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CombustionGeneratorMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("water", water.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        water.load(registries, tag.getCompound("water"));
    }
}
