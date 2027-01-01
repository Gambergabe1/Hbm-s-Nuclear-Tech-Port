package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachinePort;
import com.hbm.menu.TurbineMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.FluidEnergyRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Makes power from steam with {@link FluidEnergyRecipe.Kind#TURBINE} recipes. */
public abstract class AbstractTurbineBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int SLOT_FILL = 3;
    public static final int SLOT_FILLED = 4;
    public static final int SLOT_COUNT = 5;
    /** Less than one run of the recipe for plain steam. */
    private static final int REMAINDER = 500;

    private final TurbineMenu.Kind kind;
    private final HbmFluidTank input;
    private final HbmFluidTank output;
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;

    protected AbstractTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, TurbineMenu.Kind kind, int maxPower) {
        super(type, pos, blockState, SLOT_COUNT, maxPower);
        this.kind = kind;
        energyStorage.setTransferRates(0, maxPower);
        input = new HbmFluidTank(kind.inputCapacity, fluid -> FluidEnergyRecipe.Kind.TURBINE.find(level, fluid) != null)
            .setRemainder(REMAINDER).setChangeListener(this::setChanged);
        output = new HbmFluidTank(kind.outputCapacity).setChangeListener(this::setChanged);
        tanks = List.of(input, output);
        fluidHandler = new MachineFluidHandler(List.of(input), List.of(output));
    }

    /** How often the recipe may run in this tick. */
    protected abstract int maxRuns(FluidEnergyRecipe recipe, int steam);

    protected abstract List<MachinePort> powerPorts();

    protected abstract List<MachinePort> fluidPorts();

    protected abstract Direction portFacing();

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public final void serverTick() {
        boolean changed = emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, input);
        changed |= fillContainerSlot(SLOT_FILL, SLOT_FILLED, output);
        if (changed) {
            setChanged();
        }
        int runs = 0;
        FluidEnergyRecipe recipe = FluidEnergyRecipe.Kind.TURBINE.find(level, input.getFluid());
        if (recipe != null) {
            recipe.flush(output);
            runs = recipe.run(input, output, maxRuns(recipe, input.getFluidAmount()));
            double power = energyStorage.getEnergyStored() + (double) runs * recipe.energy();
            energyStorage.setEnergyStored((int) Math.min(power, energyStorage.getMaxEnergyStored()));
        }
        setActive(runs > 0);
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, portFacing(), powerPorts(), energyStorage);
        MachinePort.pushFluid(level, worldPosition, portFacing(), fluidPorts(), output);
    }

    @Override
    protected final boolean canInsert(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAIN || slot == SLOT_FILL;
    }

    @Override
    protected final boolean canExtract(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAINED || slot == SLOT_FILLED;
    }

    @Override
    public final boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_FILL -> FluidContainerSlot.hasFluidHandler(stack);
            default -> false;
        };
    }

    @Override
    protected final AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TurbineMenu(kind, containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("input", input.save(registries, new CompoundTag()));
        tag.put("output", output.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        input.load(registries, tag.getCompound("input"));
        output.load(registries, tag.getCompound("output"));
    }
}
