package com.hbm.blockentity.safe;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.energy.HbmLongEnergyStorage;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.entity.effect.Gravity;
import com.hbm.machine.MachinePort;
import com.hbm.menu.LongData;
import com.hbm.menu.SafeReactorMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;
import com.hbm.safe.SafeCore;
import com.hbm.safe.SafeReactor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Feeds antimatter and antischrabidium to a tiny black hole. Its coolant goes in a circle: once it is hot, the reactor pauses until it has cooled down.
 */
public final class SafeCoreBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_CORE = 1;
    public static final int SLOT_ANTIMATTER_IN = 2;
    public static final int SLOT_ANTISCHRABIDIUM_IN = 3;
    public static final int SLOT_ANTIMATTER_OUT = 4;
    public static final int SLOT_ANTISCHRABIDIUM_OUT = 5;
    public static final int SLOT_COUNT = 6;
    public static final int FLAG_ON = 1;
    /** How high above the block the black hole floats. */
    public static final double CENTER_HEIGHT = 2.5D;

    private static final int HULL_CHECK_INTERVAL = 20;
    private static final int GROWTH_CHANCE = 2048;
    private static final double PULL_RANGE = 6.0D;
    /** Without the hull nothing holds it back. */
    private static final double FREE_PULL_RANGE = 30.0D;
    private static final double EVENT_HORIZON = 1.0D;
    private static final List<MachinePort> PORTS = ports();

    private final HbmLongEnergyStorage power = new HbmLongEnergyStorage(SafeReactor.POWER_CAPACITY, 0L, SafeReactor.POWER_CAPACITY).setChangeListener(this::setChanged);
    private final IEnergyStorage powerOutput = power.createView(() -> false, () -> true);
    private final HbmFluidTank coolant = tank(SafeReactor.COOLANT_CAPACITY, HbmFluids.COOLANT);
    private final HbmFluidTank antimatter = tank(SafeReactor.FUEL_CAPACITY, HbmFluids.AMAT);
    private final HbmFluidTank antischrabidium = tank(SafeReactor.FUEL_CAPACITY, HbmFluids.ASCHRAB);
    private final List<HbmFluidTank> tanks = List.of(coolant, antimatter, antischrabidium);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private boolean on;
    private boolean coolingDown;
    private boolean complete;
    /** What clients see floating in the reactor. */
    private ItemStack shownCore = ItemStack.EMPTY;

    public SafeCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.FWATZ_CORE.get(), pos, blockState, SLOT_COUNT, 0);
    }

    private HbmFluidTank tank(int capacity, HbmFluids.FluidEntry fluid) {
        return new HbmFluidTank(capacity, stack -> stack.is(fluid.fluidType().get())).setChangeListener(this::setChanged);
    }

    private static List<MachinePort> ports() {
        List<MachinePort> ports = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int height : SafeReactor.HATCH_HEIGHTS) {
                ports.add(new MachinePort(side.getNormal().multiply(SafeReactor.HATCH_DISTANCE + 1).above(height), side));
            }
        }
        return List.copyOf(ports);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    public IEnergyStorage getPowerOutput() {
        return powerOutput;
    }

    public void toggle() {
        on = !on;
        setChanged();
    }

    /** Whether the whole hull stands around it. */
    public boolean isComplete() {
        return complete;
    }

    /** Null while there is none. */
    @Nullable
    public SafeCore getShownCore() {
        return SafeCore.of(shownCore);
    }

    @Override
    protected int option() {
        return on ? FLAG_ON : 0;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_ANTISCHRABIDIUM_IN;
    }

    /** A core stays until it is fully grown. */
    @Override
    protected boolean canExtract(int slot) {
        if (slot == SLOT_CORE) {
            SafeCore core = SafeCore.of(items.get(SLOT_CORE));
            return core == null || core.growsInto().isEmpty();
        }
        return slot > SLOT_ANTISCHRABIDIUM_IN;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot != SLOT_CORE || isCore(stack);
    }

    /** The sword is no core, but it takes up what is left of one. */
    public static boolean isCore(ItemStack stack) {
        return SafeCore.of(stack) != null || stack.is(HbmItems.METEORITE_SWORD_BALEFUL);
    }

    /** Players stand at the hatches, which are further away than what other machines allow. */
    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player, SafeReactor.HATCH_DISTANCE + Container.DEFAULT_DISTANCE_BUFFER);
    }

    @Override
    public void serverTick() {
        if (level.getGameTime() % HULL_CHECK_INTERVAL == 0) {
            boolean wasComplete = complete;
            complete = SafeReactor.HULL.isComplete(level, worldPosition, Direction.NORTH);
            if (complete != wasComplete) {
                syncToClients();
            }
        }
        pull();
        if (!complete) {
            setActive(false);
            return;
        }
        emptyContainerSlot(SLOT_ANTIMATTER_IN, SLOT_ANTIMATTER_OUT, antimatter);
        emptyContainerSlot(SLOT_ANTISCHRABIDIUM_IN, SLOT_ANTISCHRABIDIUM_OUT, antischrabidium);
        if (isActive() && items.get(SLOT_CORE).is(HbmItems.METEORITE_SWORD_BALEFUL)) {
            items.set(SLOT_CORE, HbmItems.METEORITE_SWORD_WARPED.get().getDefaultInstance());
            setChanged();
        }
        SafeCore core = SafeCore.of(items.get(SLOT_CORE));
        setActive(on && core != null && run(core));
        HbmEnergyHelper.dischargeStorageToItem(powerOutput, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        // One transfer moves less than what the reactor makes, so each side gets its own.
        for (MachinePort port : PORTS) {
            MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, List.of(port), powerOutput);
        }
        if (!ItemStack.isSameItem(shownCore, items.get(SLOT_CORE))) {
            syncToClients();
        }
    }

    /** Returns whether it makes power. */
    private boolean run(SafeCore core) {
        if (coolingDown) {
            int amount = coolant.getFluidAmount() + core.coolantRecovery();
            coolant.setFluid(new FluidStack(HbmFluids.COOLANT.source().get(), Math.min(amount, coolant.getCapacity())));
            coolingDown = amount < coolant.getCapacity();
            return false;
        }
        if (coolant.isEmpty()) {
            coolingDown = true;
            return false;
        }
        if (antimatter.getFluidAmount() < core.antimatter() || antischrabidium.getFluidAmount() < core.antischrabidium()) {
            return false;
        }
        coolant.drain(core.coolant(), IFluidHandler.FluidAction.EXECUTE);
        antimatter.drain(core.antimatter(), IFluidHandler.FluidAction.EXECUTE);
        antischrabidium.drain(core.antischrabidium(), IFluidHandler.FluidAction.EXECUTE);
        power.setEnergyStored(power.getEnergyStored() + core.power());
        RandomSource random = level.random;
        if (core.growsInto().isPresent() && random.nextInt(GROWTH_CHANCE) == 0) {
            items.set(SLOT_CORE, new ItemStack(core.growsInto().get()));
            setChanged();
        }
        return true;
    }

    private void pull() {
        SafeCore core = SafeCore.of(level.isClientSide ? shownCore : items.get(SLOT_CORE));
        if (core != null) {
            Vec3 center = Vec3.atBottomCenterOf(worldPosition).add(0.0D, CENTER_HEIGHT, 0.0D);
            Gravity.pull(level, null, center, complete ? PULL_RANGE : FREE_PULL_RANGE, core.pull(), EVENT_HORIZON, (serverLevel, entity) -> {
                Gravity.crush(serverLevel, entity, null);
                return false;
            });
        }
    }

    @Override
    public void clientTick() {
        pull();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.fusionaryWatzPlant");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SafeReactorMenu(containerId, inventory, this, menuData, LongData.sending(power::getEnergyStored));
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        shownCore = items.get(SLOT_CORE).copy();
        tag.putBoolean("complete", complete);
        tag.put("core", shownCore.saveOptional(registries));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("stored_power", power.getEnergyStored());
        tag.putBoolean("on", on);
        tag.putBoolean("cooling_down", coolingDown);
        tag.putBoolean("complete", complete);
        tag.put("coolant", coolant.save(registries, new CompoundTag()));
        tag.put("antimatter", antimatter.save(registries, new CompoundTag()));
        tag.put("antischrabidium", antischrabidium.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        power.setEnergyStored(tag.getLong("stored_power"));
        on = tag.getBoolean("on");
        coolingDown = tag.getBoolean("cooling_down");
        complete = tag.getBoolean("complete");
        coolant.load(registries, tag.getCompound("coolant"));
        antimatter.load(registries, tag.getCompound("antimatter"));
        antischrabidium.load(registries, tag.getCompound("antischrabidium"));
        shownCore = ItemStack.parseOptional(registries, tag.getCompound("core"));
    }
}
