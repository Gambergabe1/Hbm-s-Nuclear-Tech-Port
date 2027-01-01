package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.OilDrillMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Drives a pipe down to an oil deposit, one block at a time, and then empties the deposit block by block. */
public abstract class AbstractOilDrillBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_OIL_CONTAINER = 1;
    public static final int SLOT_OIL_FILLED = 2;
    public static final int SLOT_GAS_CONTAINER = 3;
    public static final int SLOT_GAS_FILLED = 4;
    public static final int SLOT_IGNITER = 5;
    public static final int SLOT_COUNT = 6;
    public static final int TANK_CAPACITY = 128_000;

    private static final int MAX_DEPTH = 250;
    private static final int MAX_BLAST_RESISTANCE = 1_000;
    private static final int MAX_DEPOSIT_SIZE = 10_000;
    private static final int GAS_BURNED = 50;
    private static final int OIL_PER_BEDROCK = 100;
    private static final int GAS_PER_BEDROCK = 10;
    private static final int PUMP_INTERVAL = 10;

    /** What the drill ran into last. The menu shows it as a light. */
    public enum Status {
        WORKING,
        /** Something too hard is in the way, or the machine has no power or space. */
        BLOCKED,
        /** There is nothing left to drill or to pump here. */
        FINISHED
    }

    /** What the machine needs to pump, or null. */
    @Nullable
    protected final HbmFluidTank solution;
    private final HbmFluidTank oil = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final HbmFluidTank gas = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> products = List.of(oil, gas);
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;
    private final int oilPerBlock;
    private final int gasPerBlock;
    private Status status = Status.WORKING;
    private boolean working;

    protected AbstractOilDrillBlockEntity(
        BlockEntityType<?> type, BlockPos pos, BlockState blockState, int maxPower, int consumption, int interval, int oilPerBlock, int gasPerBlock
    ) {
        this(type, pos, blockState, SLOT_COUNT, maxPower, consumption, interval, oilPerBlock, gasPerBlock, null);
    }

    /** For machines with additional slots, which hold upgrades. */
    protected AbstractOilDrillBlockEntity(
        BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int maxPower, int consumption, int interval,
        int oilPerBlock, int gasPerBlock, @Nullable HbmFluidTank solution
    ) {
        super(type, pos, blockState, slotCount, maxPower);
        this.solution = solution;
        tanks = solution == null ? products : List.of(oil, gas, solution);
        fluidHandler = new MachineFluidHandler(solution == null ? List.of() : List.of(solution), products);
        this.consumption = consumption;
        this.maxProgress = interval;
        this.oilPerBlock = oilPerBlock;
        this.gasPerBlock = gasPerBlock;
    }

    /** Where oil and gas leave the machine. */
    protected abstract List<MachinePort> ports();

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** Sets how fast the machine works and what it uses. */
    protected void applyUpgrades() {
    }

    /** Called whenever a block of oil was pumped. */
    protected void onPumped() {
    }

    /** Whether the machine gets oil out of bedrock. That never runs out, but there is less of it. */
    protected boolean pumpsBedrock() {
        return false;
    }

    private boolean burnsGas() {
        return items.get(SLOT_IGNITER).is(HbmItems.FUSE.get());
    }

    private Status shownStatus() {
        return isActive() ? status : Status.BLOCKED;
    }

    /** The drill's light in the lowest two bits, the one of the gas tank above it. */
    @Override
    protected final int option() {
        return shownStatus().ordinal() | (gas.isEmpty() ? 0 : burnsGas() ? 2 : 1) << 2;
    }

    /** Whether the machine is drilling or pumping, for the renderer. */
    public final boolean isWorking() {
        return working;
    }

    @Override
    public final void serverTick() {
        boolean changed = fillContainerSlot(SLOT_OIL_CONTAINER, SLOT_OIL_FILLED, oil);
        changed |= fillContainerSlot(SLOT_GAS_CONTAINER, SLOT_GAS_FILLED, gas);
        if (changed) {
            setChanged();
        }
        applyUpgrades();
        tickJob();
        if (burnsGas()) {
            gas.drain(GAS_BURNED, IFluidHandler.FluidAction.EXECUTE);
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            products.forEach(tank -> MachinePort.pushFluid(level, worldPosition, facing, ports(), tank));
        }
        if (working != (shownStatus() == Status.WORKING)) {
            working = !working;
            syncToClients();
        }
    }

    @Override
    protected boolean hasInputs() {
        return true;
    }

    @Override
    protected final boolean hasOutputSpace() {
        return oil.getSpace() > 0 && gas.getSpace() > 0;
    }

    @Override
    protected final void finishJob() {
        status = drill();
    }

    private Status drill() {
        BlockPos.MutableBlockPos pos = worldPosition.mutable();
        int bottom = Math.max(level.getMinBuildHeight(), worldPosition.getY() - MAX_DEPTH);
        for (int y = worldPosition.getY() - 1; y >= bottom; y--) {
            BlockState state = level.getBlockState(pos.setY(y));
            if (state.is(HbmBlocks.OIL_PIPE.get())) {
                continue;
            }
            if (state.is(HbmBlocks.ORE_OIL.get()) || state.is(HbmBlocks.ORE_OIL_EMPTY.get()) || isBedrockOil(state)) {
                return pump(pos.immutable()) ? Status.WORKING : Status.FINISHED;
            }
            if (state.canBeReplaced() || state.getBlock().getExplosionResistance() < MAX_BLAST_RESISTANCE) {
                level.setBlock(pos, HbmBlocks.OIL_PIPE.get().defaultBlockState(), Block.UPDATE_ALL);
                return y == bottom ? Status.FINISHED : Status.WORKING;
            }
            // The bedrock floor is the end of the world, not an obstacle.
            return y < level.getMinBuildHeight() + 5 ? Status.FINISHED : Status.BLOCKED;
        }
        return Status.FINISHED;
    }

    private boolean isBedrockOil(BlockState state) {
        return pumpsBedrock() && state.is(HbmBlocks.ORE_BEDROCK_OIL.get());
    }

    /** Takes one block of oil from anywhere in the deposit that the pipe has reached. */
    private boolean pump(BlockPos start) {
        List<BlockPos> full = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(seen);
        while (!queue.isEmpty() && seen.size() < MAX_DEPOSIT_SIZE) {
            BlockPos pos = queue.remove();
            BlockState state = level.getBlockState(pos);
            if (state.is(HbmBlocks.ORE_OIL.get()) || isBedrockOil(state)) {
                full.add(pos);
            } else if (state.is(HbmBlocks.ORE_OIL_EMPTY.get())) {
                for (Direction direction : Direction.values()) {
                    BlockPos next = pos.relative(direction);
                    if (level.isLoaded(next) && seen.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        if (full.isEmpty()) {
            return false;
        }
        BlockPos pumped = full.get(level.random.nextInt(full.size()));
        boolean bedrock = isBedrockOil(level.getBlockState(pumped));
        if (!bedrock) {
            level.setBlock(pumped, HbmBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        int oilAmount = bedrock ? OIL_PER_BEDROCK : oilPerBlock;
        int gasAmount = bedrock ? GAS_PER_BEDROCK + level.random.nextInt(50) : gasPerBlock + level.random.nextInt(401);
        oil.fill(new FluidStack(HbmFluids.OIL.source().get(), oilAmount), IFluidHandler.FluidAction.EXECUTE);
        gas.fill(new FluidStack(HbmFluids.GAS.source().get(), gasAmount), IFluidHandler.FluidAction.EXECUTE);
        onPumped();
        level.playSound(null, worldPosition, SoundEvents.GENERIC_SWIM, SoundSource.BLOCKS, 2.0F, 0.5F);
        return true;
    }

    @Override
    protected final boolean canInsert(int slot) {
        return slot < SLOT_COUNT && slot != SLOT_OIL_FILLED && slot != SLOT_GAS_FILLED;
    }

    @Override
    protected final boolean canExtract(int slot) {
        return slot == SLOT_OIL_FILLED || slot == SLOT_GAS_FILLED;
    }

    @Override
    public final boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_OIL_CONTAINER, SLOT_GAS_CONTAINER -> FluidContainerSlot.hasFluidHandler(stack);
            case SLOT_IGNITER -> stack.is(HbmItems.FUSE.get());
            default -> slot >= SLOT_COUNT && MachineUpgrades.isUpgrade(stack);
        };
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new OilDrillMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected final void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("working", working);
    }

    @Override
    protected final void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("oil", oil.save(registries, new CompoundTag()));
        tag.put("gas", gas.save(registries, new CompoundTag()));
        if (solution != null) {
            tag.put("solution", solution.save(registries, new CompoundTag()));
        }
    }

    @Override
    protected final void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        working = tag.getBoolean("working");
        oil.load(registries, tag.getCompound("oil"));
        gas.load(registries, tag.getCompound("gas"));
        if (solution != null) {
            solution.load(registries, tag.getCompound("solution"));
        }
    }
}
