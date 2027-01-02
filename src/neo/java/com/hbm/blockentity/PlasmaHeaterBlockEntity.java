package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.FusionReactorBlock;
import com.hbm.menu.PlasmaHeaterMenu;
import com.hbm.recipe.PlasmaHeatingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Heats two fuels up to a plasma and fires it into the fusion reactor in front of it. */
public final class PlasmaHeaterBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_COUNT = 1;
    public static final int FUEL_CAPACITY = 16_000;
    public static final int PLASMA_CAPACITY = 64_000;
    public static final int MAX_POWER = 2_000_000_000;

    private static final int RUNS_PER_TICK = 50;
    private static final int PLASMA_PER_TICK = 40;
    /** Where the torus of the reactor has to be. */
    private static final Vec3i TARGET = new Vec3i(0, 2, 11);

    private final HbmFluidTank first = new HbmFluidTank(FUEL_CAPACITY, fluid -> acceptsFuel(fluid, true)).setChangeListener(this::setChanged);
    private final HbmFluidTank second = new HbmFluidTank(FUEL_CAPACITY, fluid -> acceptsFuel(fluid, false)).setChangeListener(this::setChanged);
    private final HbmFluidTank plasma = new HbmFluidTank(PLASMA_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(first, second, plasma);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(first, second), List.of());

    public PlasmaHeaterBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.PLASMA_HEATER.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    /** The first fuel to arrive takes an empty tank; the other tank is for whatever it can be paired with. */
    private boolean acceptsFuel(FluidStack fluid, boolean intoFirst) {
        FluidStack here = (intoFirst ? first : second).getFluid();
        FluidStack other = (intoFirst ? second : first).getFluid();
        return here.isEmpty()
            ? !FluidStack.isSameFluidSameComponents(other, fluid) && PlasmaHeatingRecipe.isFuel(level, fluid, other)
            : FluidStack.isSameFluidSameComponents(here, fluid);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        heatFuel();
        if (!plasma.isEmpty()) {
            BlockPos target = worldPosition.offset(AbstractMultiblockMachineBlock.rotate(TARGET, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)));
            if (level.isLoaded(target) && level.getBlockState(target).getBlock() instanceof FusionReactorBlock block
                && block.machineAt(level, level.getBlockState(target), target) instanceof FusionReactorBlockEntity reactor) {
                int fired = reactor.acceptPlasma(plasma.getFluid().copyWithAmount(Math.min(plasma.getFluidAmount(), PLASMA_PER_TICK)));
                plasma.drain(fired, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private void heatFuel() {
        PlasmaHeatingRecipe recipe = first.isEmpty() || second.isEmpty() ? null : PlasmaHeatingRecipe.find(level, first.getFluid(), second.getFluid());
        if (recipe == null) {
            return;
        }
        int firstAmount = recipe.amount(first.getFluid(), second.getFluid());
        int secondAmount = recipe.amount(second.getFluid(), first.getFluid());
        FluidStack product = recipe.result();
        // Plasma of another kind is let out.
        int kept = FluidStack.isSameFluidSameComponents(plasma.getFluid(), product) ? plasma.getFluidAmount() : 0;
        int runs = Math.min(RUNS_PER_TICK, (PLASMA_CAPACITY - kept) / product.getAmount());
        runs = Math.min(runs, Math.min(first.getFluidAmount() / firstAmount, second.getFluidAmount() / secondAmount));
        runs = Math.min(runs, energyStorage.getEnergyStored() / recipe.power());
        if (runs > 0) {
            energyStorage.consumeEnergy(runs * recipe.power());
            first.drain(runs * firstAmount, IFluidHandler.FluidAction.EXECUTE);
            second.drain(runs * secondAmount, IFluidHandler.FluidAction.EXECUTE);
            plasma.setFluid(product.copyWithAmount(kept + runs * product.getAmount()));
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return HbmEnergyHelper.canDischargeIntoMachine(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.plasmaHeater");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new PlasmaHeaterMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("first", first.save(registries, new CompoundTag()));
        tag.put("second", second.save(registries, new CompoundTag()));
        tag.put("plasma", plasma.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        first.load(registries, tag.getCompound("first"));
        second.load(registries, tag.getCompound("second"));
        plasma.load(registries, tag.getCompound("plasma"));
    }
}
