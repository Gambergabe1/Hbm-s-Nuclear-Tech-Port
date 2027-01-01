package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmFluids;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import java.util.Map;

/** Burns liquid fuel, each cylinder 1 mB per tick. */
public abstract class AbstractEngineBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int TANK_CAPACITY = 16_000;
    /** More cylinders use the fuel a little better. */
    private static final double CYLINDER_BONUS = 1.15D;
    /** Nitan makes so much power at once that it needs a larger buffer. */
    private static final int NITAN_BUFFER = 10;

    private final int buffer;
    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, fluid -> energyPerMillibucket(fluid) > 0).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    protected AbstractEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int buffer) {
        super(type, pos, blockState, slotCount, buffer);
        this.buffer = buffer;
        energyStorage.setTransferRates(0, Integer.MAX_VALUE);
    }

    /** How well the engine burns the grades it can use. */
    protected abstract Map<HbmDataMaps.FuelGrade, Double> efficiency();

    /** How many cylinders can run; 0 if the engine is not complete. */
    protected abstract int cylinders();

    protected abstract List<MachinePort> powerPorts();

    /** Ticks from one bang to the next. */
    protected abstract int soundInterval();

    protected abstract float soundVolume();

    private int energyPerMillibucket(FluidStack fluid) {
        HbmDataMaps.CombustionFuel fuel = HbmDataMaps.combustionFuel(fluid);
        return fuel == null ? 0 : (int) (fuel.energy() / 1_000 * efficiency().getOrDefault(fuel.grade(), 0.0D));
    }

    /** The lines about the fuels in the tooltip of an engine. */
    public static void addEfficiencyTooltip(Map<HbmDataMaps.FuelGrade, Double> efficiency, List<Component> tooltip) {
        tooltip.add(Component.translatable("trait.fuelefficiency").withStyle(ChatFormatting.YELLOW));
        for (HbmDataMaps.FuelGrade grade : HbmDataMaps.FuelGrade.values()) {
            if (efficiency.containsKey(grade)) {
                tooltip.add(Component.literal(" ").append(Component.translatable("trait.fuelefficiency.desc", grade.displayName(), Math.round(efficiency.get(grade) * 100.0D))));
            }
        }
    }

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public void serverTick() {
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank)) {
            setChanged();
        }
        energyStorage.setCapacity(tank.getFluid().is(HbmFluids.NITAN.source().get()) ? buffer * NITAN_BUFFER : buffer);
        int cylinders = cylinders();
        int energy = energyPerMillibucket(tank.getFluid());
        boolean running = cylinders > 0 && energy > 0;
        if (running) {
            tank.drain(cylinders, IFluidHandler.FluidAction.EXECUTE);
            double power = energyStorage.getEnergyStored() + (int) (energy * Math.pow(cylinders, CYLINDER_BONUS));
            energyStorage.setEnergyStored((int) Math.min(power, energyStorage.getMaxEnergyStored()));
            if (level.getGameTime() % soundInterval() == 0) {
                level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, soundVolume(), 0.5F);
            }
        }
        setActive(running);
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, powerPorts(), energyStorage);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_DRAINED;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAINED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            default -> false;
        };
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
    }
}
