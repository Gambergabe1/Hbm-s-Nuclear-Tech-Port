package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.item.machine.ChemistryTemplateItem;
import com.hbm.menu.ChemicalPlantMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.ChemistryRecipe;
import com.hbm.recipe.IngredientMatcher;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ChemicalPlantBlockEntity extends AbstractTemplateMachineBlockEntity {
    public static final int OUTPUT_START = 5;
    public static final int OUTPUT_END = OUTPUT_START + ChemistryRecipe.MAX_ITEMS;
    /** Containers to fill with products, and where they go once full. */
    public static final int FILL_START = 9;
    public static final int FILLED_START = 11;
    public static final int INPUT_START = 13;
    public static final int INPUT_END = INPUT_START + ChemistryRecipe.MAX_ITEMS;
    /** Containers to empty into the input tanks, and where they go once empty. */
    public static final int DRAIN_START = 17;
    public static final int DRAINED_START = 19;
    public static final int SLOT_COUNT = 21;
    public static final int TANK_CAPACITY = 24_000;
    public static final int TANKS = 2 * ChemistryRecipe.MAX_FLUIDS;
    /** The renderer shows the filling of a tank in this many steps. */
    public static final int FLUID_LEVELS = 16;

    private static final int PUMP_INTERVAL = 10;
    /** Blocks that touch the ports, as offsets for a machine that faces north. */
    private static final List<Port> PORTS = List.of(
        new Port(new Vec3i(0, 0, -3), true),
        new Port(new Vec3i(1, 0, -3), true),
        new Port(new Vec3i(0, 0, 2), false),
        new Port(new Vec3i(1, 0, 2), false)
    );

    private record Port(Vec3i offset, boolean front) {
    }

    private final List<HbmFluidTank> inputTanks = IntStream.range(0, ChemistryRecipe.MAX_FLUIDS)
        .mapToObj(i -> new HbmFluidTank(TANK_CAPACITY, fluid -> accepts(i, fluid)).setChangeListener(this::setChanged))
        .toList();
    private final List<HbmFluidTank> outputTanks = IntStream.range(0, ChemistryRecipe.MAX_FLUIDS)
        .mapToObj(i -> new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged))
        .toList();
    private final List<HbmFluidTank> tanks = Stream.concat(inputTanks.stream(), outputTanks.stream()).toList();
    private final IFluidHandler fluidHandler = new MachineFluidHandler(inputTanks, outputTanks);

    @Nullable
    private ChemistryRecipe recipe;
    private List<FluidStack> shownFluids = List.of();

    public ChemicalPlantBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_CHEMPLANT.get(), pos, blockState, SLOT_COUNT, INPUT_START, INPUT_END,
            LEFT_CONTAINER, RIGHT_CONTAINER, HbmItems.METEORITE_SWORD_MACHINED, HbmItems.METEORITE_SWORD_TREATED
        );
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** For the renderer. */
    public FluidStack getInputFluid(int tank) {
        return inputTanks.get(tank).getFluid();
    }

    private static int fluidLevel(FluidStack fluid) {
        return fluid.getAmount() * FLUID_LEVELS / TANK_CAPACITY;
    }

    private boolean accepts(int tank, FluidStack fluid) {
        return recipe != null && tank < recipe.fluidIngredients().size() && recipe.fluidIngredients().get(tank).ingredient().test(fluid);
    }

    @Override
    public void serverTick() {
        recipe = ChemistryTemplateItem.getRecipe(items.get(SLOT_TEMPLATE), level.getRecipeManager());
        applyUpgrades(recipe == null ? 0 : recipe.duration());
        if (recipe != null) {
            emptyUnfittingTanks(recipe);
        }
        boolean changed = false;
        for (int i = 0; i < ChemistryRecipe.MAX_FLUIDS; i++) {
            changed |= emptyContainerSlot(DRAIN_START + i, DRAINED_START + i, inputTanks.get(i));
            changed |= fillContainerSlot(FILL_START + i, FILLED_START + i, outputTanks.get(i));
        }
        if (changed) {
            setChanged();
        }
        tickJob();
        exchangeWithContainers();
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            pumpProducts();
        }
        updateShownFluids();
    }

    /** A new template flushes whatever it has no use for. */
    private void emptyUnfittingTanks(ChemistryRecipe recipe) {
        for (int i = 0; i < ChemistryRecipe.MAX_FLUIDS; i++) {
            if (!inputTanks.get(i).isEmpty() && !accepts(i, inputTanks.get(i).getFluid())) {
                inputTanks.get(i).setFluid(FluidStack.EMPTY);
            }
            if (i >= recipe.fluidResults().size() || !FluidStack.isSameFluidSameComponents(outputTanks.get(i).getFluid(), recipe.fluidResults().get(i))) {
                outputTanks.get(i).setFluid(FluidStack.EMPTY);
            }
        }
    }

    private void pumpProducts() {
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        for (HbmFluidTank tank : outputTanks) {
            for (Port port : PORTS) {
                if (tank.isEmpty()) {
                    break;
                }
                BlockPos pos = worldPosition.offset(AbstractMultiblockMachineBlock.rotate(port.offset, facing));
                Direction outward = port.front ? facing : facing.getOpposite();
                IFluidHandler target = level.isLoaded(pos) ? level.getCapability(Capabilities.FluidHandler.BLOCK, pos, outward.getOpposite()) : null;
                if (target != null) {
                    FluidUtil.tryFluidTransfer(target, tank, tank.getFluidAmount(), true);
                }
            }
        }
    }

    private void updateShownFluids() {
        boolean same = shownFluids.size() == inputTanks.size();
        for (int i = 0; same && i < inputTanks.size(); i++) {
            FluidStack fluid = getInputFluid(i);
            same = FluidStack.isSameFluidSameComponents(fluid, shownFluids.get(i)) && fluidLevel(fluid) == fluidLevel(shownFluids.get(i));
        }
        if (!same) {
            shownFluids = inputTanks.stream().map(tank -> tank.getFluid().copy()).toList();
            syncToClients();
        }
    }

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() instanceof ChemistryTemplateItem;
    }

    @Override
    protected List<SizedIngredient> ingredients() {
        return recipe == null ? List.of() : recipe.sizedIngredients();
    }

    @Override
    protected boolean isOutput(int slot) {
        return slot >= OUTPUT_START && slot < OUTPUT_END || slot >= FILLED_START && slot < INPUT_START || slot >= DRAINED_START;
    }

    @Override
    protected boolean canInsert(int slot) {
        return super.canInsert(slot) || slot >= FILL_START && slot < FILLED_START || slot >= DRAIN_START && slot < DRAINED_START;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot >= FILL_START && slot < FILLED_START) {
            return FluidContainerSlot.hasFluidHandler(stack) && FluidUtil.getFluidContained(stack).isEmpty();
        }
        if (slot >= DRAIN_START && slot < DRAINED_START) {
            return FluidUtil.getFluidContained(stack).isPresent();
        }
        return super.canPlaceItem(slot, stack);
    }

    @Override
    protected boolean hasInputs() {
        if (recipe == null || IngredientMatcher.findConsumption(recipe.sizedIngredients(), inputs()) == null) {
            return false;
        }
        List<SizedFluidIngredient> fluids = recipe.fluidIngredients();
        for (int i = 0; i < fluids.size(); i++) {
            if (!fluids.get(i).test(inputTanks.get(i).getFluid())) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected boolean hasOutputSpace() {
        List<FluidStack> fluids = recipe.fluidResults();
        for (int i = 0; i < fluids.size(); i++) {
            if (outputTanks.get(i).getFluidAmount() + fluids.get(i).getAmount() > TANK_CAPACITY) {
                return false;
            }
        }
        return storeProducts(new ArrayList<>(items.subList(OUTPUT_START, OUTPUT_END).stream().map(ItemStack::copy).toList()));
    }

    /** Adds the job's items to these slots, or returns false if they do not fit. */
    private boolean storeProducts(List<ItemStack> slots) {
        for (ItemStack result : recipe.results()) {
            int target = -1;
            for (int slot = 0; slot < slots.size() && target < 0; slot++) {
                ItemStack held = slots.get(slot);
                if (ItemStack.isSameItemSameComponents(held, result) && held.getCount() + result.getCount() <= held.getMaxStackSize()) {
                    target = slot;
                }
            }
            for (int slot = 0; slot < slots.size() && target < 0; slot++) {
                if (slots.get(slot).isEmpty()) {
                    target = slot;
                }
            }
            if (target < 0) {
                return false;
            }
            slots.set(target, result.copyWithCount(slots.get(target).getCount() + result.getCount()));
        }
        return true;
    }

    @Override
    protected void finishJob() {
        takeIngredients();
        for (int i = 0; i < recipe.fluidIngredients().size(); i++) {
            inputTanks.get(i).drain(recipe.fluidIngredients().get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        storeProducts(items.subList(OUTPUT_START, OUTPUT_END));
        for (int i = 0; i < recipe.fluidResults().size(); i++) {
            outputTanks.get(i).fill(recipe.fluidResults().get(i).copy(), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Steam from the exhaust on the roof. */
    @Override
    public void clientTick() {
        if (isActive() && level.random.nextInt(3) == 0) {
            Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            Vec3i eighths = AbstractMultiblockMachineBlock.rotate(new Vec3i(-1, 0, -9), facing);
            level.addParticle(
                ParticleTypes.CLOUD,
                worldPosition.getX() + 0.5D + eighths.getX() / 8.0D,
                worldPosition.getY() + 3.0D,
                worldPosition.getZ() + 0.5D + eighths.getZ() / 8.0D,
                0.0D, 0.1D, 0.0D
            );
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.chemplant");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ChemicalPlantMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < inputTanks.size(); i++) {
            tag.put("tank" + i, inputTanks.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void saveJobData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < tanks.size(); i++) {
            tag.put("tank" + i, tanks.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadJobData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < tanks.size(); i++) {
            tanks.get(i).load(registries, tag.getCompound("tank" + i));
        }
    }
}
