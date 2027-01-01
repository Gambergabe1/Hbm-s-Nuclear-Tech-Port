package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractLitFacingMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.BoilerMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.BoilingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Heats up and boils a fluid once it is hot enough, the faster the hotter it gets. Temperatures are in hundredths of a degree. */
public abstract class AbstractBoilerBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** Fuel, or a battery if the boiler is electric. */
    public static final int SLOT_HEATING = 0;
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int SLOT_FILL = 3;
    public static final int SLOT_FILLED = 4;
    public static final int SLOT_COUNT = 5;

    private static final int MIN_HEAT = 2_000;
    /** Every boiling step does this many runs of the recipe. */
    private static final int RUNS_PER_STEP = 5;
    /** What each step after the first costs on top. */
    private static final int EXTRA_STEP_COST = 15;
    private static final int PUMP_INTERVAL = 10;

    private final HbmFluidTank input;
    private final HbmFluidTank output;
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;
    private final int maxHeat;
    private final int cooling;
    private final int stepCost;
    private int heat = MIN_HEAT;

    protected AbstractBoilerBlockEntity(
        BlockEntityType<?> type, BlockPos pos, BlockState blockState, int maxPower, int tankCapacity, int maxHeat, int cooling, int stepCost
    ) {
        super(type, pos, blockState, SLOT_COUNT, maxPower);
        this.maxHeat = maxHeat;
        this.cooling = cooling;
        this.stepCost = stepCost;
        input = new HbmFluidTank(tankCapacity, fluid -> BoilingRecipe.find(level, fluid) != null).setRemainder(50).setChangeListener(this::setChanged);
        output = new HbmFluidTank(tankCapacity).setChangeListener(this::setChanged);
        tanks = List.of(input, output);
        fluidHandler = new MachineFluidHandler(List.of(input), List.of(output));
    }

    /** Uses up fuel or power and returns how much the temperature changes. */
    protected abstract int burn(@Nullable BoilingRecipe recipe);

    /** Whether the heating is on. */
    protected abstract boolean isHeating();

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** The menu reads this as an unsigned short, so it is sent in whole degrees. */
    @Override
    protected final int option() {
        return heat / 100;
    }

    @Override
    public final void serverTick() {
        boolean changed = emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, input);
        changed |= fillContainerSlot(SLOT_FILL, SLOT_FILLED, output);
        BoilingRecipe recipe = BoilingRecipe.find(level, input.getFluid());
        int previousHeat = heat;
        heat -= heat > MIN_HEAT ? cooling : 0;
        heat = Math.min(heat + burn(recipe), maxHeat);
        if (recipe != null) {
            boil(recipe);
        }
        heat = Mth.clamp(heat, MIN_HEAT, maxHeat);
        if (changed || heat != previousHeat) {
            setChanged();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, output);
        }
        setActive(isHeating());
        if (getBlockState().getValue(AbstractLitFacingMachineBlock.LIT) != isActive()) {
            level.setBlock(worldPosition, getBlockState().setValue(AbstractLitFacingMachineBlock.LIT, isActive()), Block.UPDATE_ALL);
        }
    }

    private void boil(BoilingRecipe recipe) {
        int taken = recipe.fluid().amount() * RUNS_PER_STEP;
        int made = recipe.result().getAmount() * RUNS_PER_STEP;
        for (int step = 0; step < heat / (recipe.temperature() * 100); step++) {
            if (input.getFluidAmount() < taken || output.fill(recipe.result().copyWithAmount(made), IFluidHandler.FluidAction.SIMULATE) < made) {
                return;
            }
            input.drain(taken, IFluidHandler.FluidAction.EXECUTE);
            output.fill(recipe.result().copyWithAmount(made), IFluidHandler.FluidAction.EXECUTE);
            heat -= stepCost + (step == 0 ? 0 : EXTRA_STEP_COST);
        }
    }

    protected abstract boolean canHeatWith(ItemStack stack);

    @Override
    protected final boolean canInsert(int slot) {
        return slot != SLOT_DRAINED && slot != SLOT_FILLED;
    }

    /** What is left of the fuel, such as an empty bucket, may be taken out too. */
    @Override
    protected final boolean canExtract(int slot) {
        return !canInsert(slot) || slot == SLOT_HEATING && !canHeatWith(items.get(slot));
    }

    @Override
    public final boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_HEATING -> canHeatWith(stack);
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_FILL -> FluidContainerSlot.hasFluidHandler(stack);
            default -> false;
        };
    }

    @Override
    protected final AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BoilerMenu(menuKind(), containerId, inventory, this, menuData);
    }

    protected abstract BoilerMenu.Kind menuKind();

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        tag.put("input", input.save(registries, new CompoundTag()));
        tag.put("output", output.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        heat = Math.max(MIN_HEAT, tag.getInt("heat"));
        input.load(registries, tag.getCompound("input"));
        output.load(registries, tag.getCompound("output"));
    }
}
