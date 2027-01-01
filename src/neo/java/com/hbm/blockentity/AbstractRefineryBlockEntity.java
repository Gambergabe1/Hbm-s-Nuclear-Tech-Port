package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Splits a fluid into several with electric power. After the slots that all of these machines share, which end with a
 * pair for each product, come the ones that only some have.
 */
public abstract class AbstractRefineryBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    /** For each product a container to fill, followed by its place once it is full. */
    public static final int FILL_START = 3;
    public static final int INPUT_CAPACITY = 64_000;
    public static final int OUTPUT_CAPACITY = 24_000;

    private static final int PUMP_INTERVAL = 10;
    /** Next to each corner of a machine that is three blocks wide. */
    protected static final List<MachinePort> CORNER_PORTS = Direction.Plane.HORIZONTAL.stream()
        .flatMap(side -> Stream.of(side.getClockWise(), side.getCounterClockWise())
            .map(corner -> new MachinePort(side.getNormal().multiply(2).relative(corner), side)))
        .toList();

    protected final HbmFluidTank input;
    /** Stays empty in machines that do not use it. */
    protected final HbmFluidTank additive;
    protected final List<HbmFluidTank> outputs;
    private final FluidProcessRecipe.Kind kind;
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;
    private final int fillEnd;

    @Nullable
    protected FluidProcessRecipe recipe;

    /** @param withAdditive whether the machine has a tank for a second fluid */
    protected AbstractRefineryBlockEntity(
        BlockEntityType<?> type, BlockPos pos, BlockState blockState, FluidProcessRecipe.Kind kind, boolean withAdditive,
        int slotCount, int maxPower, int consumption, int duration
    ) {
        super(type, pos, blockState, slotCount, maxPower);
        this.kind = kind;
        this.consumption = consumption;
        this.maxProgress = duration;
        this.fillEnd = FILL_START + 2 * kind.maxResults;
        input = new HbmFluidTank(INPUT_CAPACITY, fluid -> kind.find(level, fluid) != null)
            .setRemainder(100)
            .setChangeListener(this::setChanged);
        additive = new HbmFluidTank(INPUT_CAPACITY, fluid -> kind.usesAdditive(level, fluid))
            .setRemainder(100)
            .setChangeListener(this::setChanged);
        outputs = IntStream.range(0, kind.maxResults)
            .mapToObj(i -> new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::setChanged))
            .toList();
        List<HbmFluidTank> inputs = withAdditive ? List.of(input, additive) : List.of(input);
        tanks = Stream.concat(inputs.stream(), outputs.stream()).toList();
        fluidHandler = new MachineFluidHandler(inputs, outputs);
    }

    protected List<MachinePort> ports() {
        return CORNER_PORTS;
    }

    /** Input, additive and outputs. */
    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** Works on the slots that only this machine has. Returns whether anything changed. */
    protected boolean tickExtraSlots() {
        return false;
    }

    @Override
    public final void serverTick() {
        boolean changed = emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, input);
        changed |= tickExtraSlots();
        recipe = kind.find(level, input.getFluid());
        tickJob();
        for (int i = 0; i < outputs.size(); i++) {
            changed |= fillContainerSlot(FILL_START + 2 * i, FILL_START + 2 * i + 1, outputs.get(i));
        }
        if (changed) {
            setChanged();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            outputs.forEach(tank -> MachinePort.pushFluid(level, worldPosition, facing, ports(), tank));
        }
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && recipe.fluid().test(input.getFluid());
    }

    @Override
    protected final boolean hasOutputSpace() {
        return recipe.fits(outputs);
    }

    @Override
    protected void finishJob() {
        recipe.run(input, outputs);
    }

    /** Puts an empty battery aside, so that pipes can take it out. */
    protected final boolean moveSpentBattery(int slot) {
        ItemStack battery = items.get(SLOT_BATTERY);
        if (battery.isEmpty() || !items.get(slot).isEmpty() || HbmEnergyHelper.getStoredEnergy(battery) > 0) {
            return false;
        }
        items.set(slot, battery);
        items.set(SLOT_BATTERY, ItemStack.EMPTY);
        return true;
    }

    public static boolean isCatalyst(ItemStack stack) {
        return stack.is(HbmItems.CATALYTIC_CONVERTER.get());
    }

    private boolean isFillSlot(int slot) {
        return slot >= FILL_START && slot < fillEnd && (slot - FILL_START) % 2 == 0;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_DRAIN || isFillSlot(slot);
    }

    @Override
    protected boolean canExtract(int slot) {
        return !canInsert(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack);
        }
        if (slot == SLOT_DRAIN) {
            return FluidUtil.getFluidContained(stack).isPresent();
        }
        return isFillSlot(slot) && FluidContainerSlot.hasFluidHandler(stack);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("input", input.save(registries, new CompoundTag()));
        for (int i = 0; i < outputs.size(); i++) {
            tag.put("output" + i, outputs.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        input.load(registries, tag.getCompound("input"));
        for (int i = 0; i < outputs.size(); i++) {
            outputs.get(i).load(registries, tag.getCompound("output" + i));
        }
    }
}
