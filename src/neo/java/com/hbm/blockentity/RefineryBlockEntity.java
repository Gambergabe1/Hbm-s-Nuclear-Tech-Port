package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.RefineryMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Splits hot oil into four products and sometimes a solid one. */
public final class RefineryBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    /** For each product a container to fill, followed by its place once it is full. */
    public static final int FILL_START = 3;
    public static final int SLOT_BYPRODUCT = 11;
    public static final int SLOT_COUNT = 12;
    public static final int PRODUCTS = FluidProcessRecipe.Kind.REFINING.maxResults;
    public static final int MAX_POWER = 1_000;
    public static final int INPUT_CAPACITY = 64_000;
    public static final int OUTPUT_CAPACITY = 24_000;

    private static final int RUNS_PER_BYPRODUCT = 50;
    private static final int PUMP_INTERVAL = 10;
    private static final List<MachinePort> PORTS = Direction.Plane.HORIZONTAL.stream()
        .flatMap(side -> Stream.of(side.getClockWise(), side.getCounterClockWise())
            .map(corner -> new MachinePort(side.getNormal().multiply(2).relative(corner), side)))
        .toList();

    private final HbmFluidTank input = new HbmFluidTank(INPUT_CAPACITY, fluid -> FluidProcessRecipe.Kind.REFINING.find(level, fluid) != null)
        .setRemainder(100)
        .setChangeListener(this::setChanged);
    private final List<HbmFluidTank> outputs = IntStream.range(0, PRODUCTS)
        .mapToObj(i -> new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::setChanged))
        .toList();
    private final List<HbmFluidTank> tanks = Stream.concat(Stream.of(input), outputs.stream()).toList();
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(input), outputs);

    @Nullable
    private FluidProcessRecipe recipe;
    private int runs;

    public RefineryBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_REFINERY.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = 1;
        consumption = 5;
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
        boolean changed = emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, input);
        recipe = FluidProcessRecipe.Kind.REFINING.find(level, input.getFluid());
        tickJob();
        for (int i = 0; i < PRODUCTS; i++) {
            changed |= fillContainerSlot(FILL_START + 2 * i, FILL_START + 2 * i + 1, outputs.get(i));
        }
        if (changed) {
            setChanged();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            outputs.forEach(tank -> MachinePort.pushFluid(level, worldPosition, facing, PORTS, tank));
        }
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && recipe.fluid().test(input.getFluid());
    }

    @Override
    protected boolean hasOutputSpace() {
        return recipe.fits(outputs);
    }

    /** A full byproduct slot does not stop the refinery; the next one is made as soon as there is space. */
    @Override
    protected void finishJob() {
        recipe.run(input, outputs);
        runs = Math.min(runs + 1, RUNS_PER_BYPRODUCT);
        if (runs == RUNS_PER_BYPRODUCT && (recipe.byproduct().isEmpty() || canMergeResultIntoSlot(SLOT_BYPRODUCT, recipe.byproduct()))) {
            mergeResultIntoSlot(SLOT_BYPRODUCT, recipe.byproduct());
            runs = 0;
        }
    }

    private static boolean isFillSlot(int slot) {
        return slot >= FILL_START && slot < SLOT_BYPRODUCT && (slot - FILL_START) % 2 == 0;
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
    protected Component getDefaultName() {
        return Component.translatable("container.machineRefinery");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RefineryMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("runs", runs);
        tag.put("input", input.save(registries, new CompoundTag()));
        for (int i = 0; i < PRODUCTS; i++) {
            tag.put("output" + i, outputs.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        runs = tag.getInt("runs");
        input.load(registries, tag.getCompound("input"));
        for (int i = 0; i < PRODUCTS; i++) {
            outputs.get(i).load(registries, tag.getCompound("output" + i));
        }
    }
}
