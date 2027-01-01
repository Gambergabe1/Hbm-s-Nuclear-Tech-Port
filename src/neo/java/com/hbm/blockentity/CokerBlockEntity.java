package com.hbm.blockentity;

import com.hbm.api.block.HeatSource;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.CokerMenu;
import com.hbm.recipe.FluidToItemRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmParticleTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Turns oil into coke and lighter oil with the heat of the heater below it. The hotter it is, the faster it works. */
public final class CokerBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** There is no battery. */
    public static final int SLOT_OUTPUT = 0;
    public static final int SLOT_COUNT = 1;
    public static final int INPUT_CAPACITY = 16_000;
    public static final int OUTPUT_CAPACITY = 8_000;
    public static final int MAX_HEAT = 100_000;
    /** The heat that one run takes. */
    public static final int HEAT_PER_RUN = 20_000;
    /** The menu shows the heat in steps of this size, as its values are small. */
    public static final int HEAT_STEP = 10;

    private static final double DIFFUSION = 0.25D;
    private static final int PUMP_INTERVAL = 10;
    private static final int SMOKE_HEIGHT = 22;

    private final HbmFluidTank input = new HbmFluidTank(INPUT_CAPACITY, fluid -> FluidToItemRecipe.Kind.COKING.find(level, fluid) != null)
        .setRemainder(100)
        .setChangeListener(this::setChanged);
    private final HbmFluidTank output = new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(input, output);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(input), List.of(output));
    private int heat;

    public CokerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_COKER.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = HEAT_PER_RUN;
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
    protected int option() {
        return heat / HEAT_STEP;
    }

    @Override
    public void serverTick() {
        int previous = heat;
        heat = HeatSource.pull(level, worldPosition, heat, MAX_HEAT, DIFFUSION);
        FluidToItemRecipe recipe = FluidToItemRecipe.Kind.COKING.find(level, input.getFluid());
        int burned = recipe != null && canRun(recipe) ? heat / 100 : 0;
        if (burned > 0) {
            heat -= burned;
            progress += burned;
            if (progress >= HEAT_PER_RUN) {
                progress -= HEAT_PER_RUN;
                run(recipe);
            }
        }
        setActive(burned > 0);
        if (heat != previous || burned > 0) {
            setChanged();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(
                level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), AbstractRefineryBlockEntity.CORNER_PORTS, output
            );
        }
    }

    private boolean canRun(FluidToItemRecipe recipe) {
        return recipe.fluid().test(input.getFluid())
            && canMergeResultIntoSlot(SLOT_OUTPUT, recipe.result())
            && recipe.byproduct().map(byproduct -> keptAmount(byproduct) + byproduct.getAmount() <= OUTPUT_CAPACITY).orElse(true);
    }

    /** What stays in the output tank when the byproduct comes in; another fluid is flushed. */
    private int keptAmount(FluidStack byproduct) {
        return FluidStack.isSameFluidSameComponents(output.getFluid(), byproduct) ? output.getFluidAmount() : 0;
    }

    private void run(FluidToItemRecipe recipe) {
        input.drain(recipe.fluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        mergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
        recipe.byproduct().ifPresent(byproduct -> output.setFluid(byproduct.copyWithAmount(keptAmount(byproduct) + byproduct.getAmount())));
    }

    /** Dark smoke from the top of the tower. */
    @Override
    public void clientTick() {
        if (isActive() && level.getGameTime() % 2L == 0L) {
            level.addAlwaysVisibleParticle(
                HbmParticleTypes.COKER_SMOKE.get(), true,
                worldPosition.getX() + 0.5D, worldPosition.getY() + SMOKE_HEIGHT, worldPosition.getZ() + 0.5D,
                0.0D, 0.0D, 0.0D
            );
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return false;
    }

    @Override
    protected boolean canExtract(int slot) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineCoker");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CokerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        tag.put("input", input.save(registries, new CompoundTag()));
        tag.put("output", output.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        heat = tag.getInt("heat");
        input.load(registries, tag.getCompound("input"));
        output.load(registries, tag.getCompound("output"));
    }
}
