package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.Wavelength;
import com.hbm.menu.SilexMenu;
import com.hbm.recipe.IsotopeSeparatingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Dissolves things and lets the beam of a free electron laser sort their isotopes. Needs no power of its own. */
public final class SilexBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_CONTAINER = 1;
    public static final int SLOT_CONTAINER_EMPTIED = 2;
    /** Where a fresh result appears before it moves to the other outputs. */
    public static final int SLOT_RESULT = 3;
    public static final int OUTPUT_START = 4;
    public static final int SLOT_COUNT = OUTPUT_START + 6;
    public static final int TANK_CAPACITY = 16_000;
    public static final int SOLUTION_CAPACITY = 16_000;
    /** Menu values behind the usual ones: amount of solution, its item, its fluid, the laser. */
    public static final int EXTRA_DATA_COUNT = 4;

    private static final int DURATION = 80;
    private static final int LOAD_INTERVAL = 21;
    /** Dissolving takes three times as much acid as there is solution afterwards. */
    private static final int ACID_PER_SOLUTION = 3;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, this::isUseful).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    private int solution;
    /** What the solution was made from: either an item or a fluid. */
    private ItemStack dissolvedItem = ItemStack.EMPTY;
    private FluidStack dissolvedFluid = FluidStack.EMPTY;
    private Wavelength laser = Wavelength.NONE;
    private Wavelength shownLaser = Wavelength.NONE;
    private int loadDelay;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index - menuData.getCount()) {
                case 0 -> solution;
                case 1 -> BuiltInRegistries.ITEM.getId(dissolvedItem.getItem());
                case 2 -> BuiltInRegistries.FLUID.getId(dissolvedFluid.getFluid());
                case 3 -> shownLaser.ordinal();
                default -> menuData.get(index);
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return menuData.getCount() + EXTRA_DATA_COUNT;
        }
    };

    public SilexBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_SILEX.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = DURATION;
    }

    /** The laser has to do this every tick. */
    void illuminate(Wavelength wavelength) {
        laser = wavelength;
    }

    public void discardSolution() {
        solution = 0;
        setChanged();
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    private boolean isUseful(FluidStack fluid) {
        return fluid.is(HbmFluids.ACID.source().get()) || level != null && findRecipe(ItemStack.EMPTY, fluid) != null;
    }

    public static boolean isIngredient(@Nullable Level level, ItemStack stack) {
        return level != null && level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.ISOTOPE_SEPARATING_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().ingredient().filter(ingredient -> ingredient.test(stack)).isPresent());
    }

    @Nullable
    private IsotopeSeparatingRecipe findRecipe(ItemStack item, FluidStack fluid) {
        return item.isEmpty() && fluid.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.ISOTOPE_SEPARATING_TYPE.get(), new IsotopeSeparatingRecipe.Input(item, fluid), level)
            .map(holder -> holder.value())
            .orElse(null);
    }

    @Override
    public void serverTick() {
        emptyContainerSlot(SLOT_CONTAINER, SLOT_CONTAINER_EMPTIED, tank);
        if (solution <= 0) {
            dissolvedItem = ItemStack.EMPTY;
            dissolvedFluid = FluidStack.EMPTY;
        }
        if (tank.getFluid().is(HbmFluids.ACID.source().get())) {
            if (++loadDelay >= LOAD_INTERVAL) {
                loadDelay = 0;
                dissolveItem();
            }
        } else {
            takeFluid();
        }
        boolean working = separate();
        setActive(working);
        if (!working) {
            progress = 0;
        }
        clearResult();
        shownLaser = laser;
        laser = Wavelength.NONE;
    }

    private void dissolveItem() {
        ItemStack input = items.get(SLOT_INPUT);
        if (input.isEmpty() || solution > 0 && !ItemStack.isSameItemSameComponents(input, dissolvedItem)) {
            return;
        }
        IsotopeSeparatingRecipe recipe = findRecipe(input, FluidStack.EMPTY);
        if (recipe != null && solution + recipe.solution() <= SOLUTION_CAPACITY && recipe.solution() <= tank.getFluidAmount()) {
            solution += recipe.solution();
            dissolvedItem = input.copyWithCount(1);
            tank.drain(recipe.solution() * ACID_PER_SOLUTION, IFluidHandler.FluidAction.EXECUTE);
            input.shrink(1);
            setChanged();
        }
    }

    private void takeFluid() {
        FluidStack fluid = tank.getFluid();
        if (fluid.isEmpty() || solution > 0 && !FluidStack.isSameFluidSameComponents(fluid, dissolvedFluid)) {
            return;
        }
        IsotopeSeparatingRecipe recipe = findRecipe(ItemStack.EMPTY, fluid);
        if (recipe != null && solution + recipe.solution() <= SOLUTION_CAPACITY && recipe.fluid().orElseThrow().amount() <= fluid.getAmount()) {
            solution += recipe.solution();
            dissolvedFluid = fluid.copyWithAmount(1);
            tank.drain(recipe.fluid().orElseThrow().amount(), IFluidHandler.FluidAction.EXECUTE);
            setChanged();
        }
    }

    private boolean separate() {
        if (solution <= 0 || laser == Wavelength.NONE || !items.get(SLOT_RESULT).isEmpty()) {
            return false;
        }
        IsotopeSeparatingRecipe recipe = findRecipe(dissolvedItem, dissolvedFluid);
        if (recipe == null || laser.compareTo(recipe.laser()) < 0 || solution < recipe.consumption()) {
            return false;
        }
        progress += (int) Math.pow(1.5D, laser.ordinal() - recipe.laser().ordinal());
        if (progress >= DURATION) {
            progress = 0;
            solution -= recipe.consumption();
            items.set(SLOT_RESULT, recipe.pickResult(level.random));
        }
        setChanged();
        return true;
    }

    /** Half full slots come first, so that the many kinds of results find room. */
    private void clearResult() {
        ItemStack result = items.get(SLOT_RESULT);
        if (result.isEmpty()) {
            return;
        }
        for (boolean empty : new boolean[] {false, true}) {
            for (int slot = OUTPUT_START; slot < SLOT_COUNT; slot++) {
                if (items.get(slot).isEmpty() == empty && canMergeResultIntoSlot(slot, result)) {
                    mergeResultIntoSlot(slot, result);
                    items.set(SLOT_RESULT, ItemStack.EMPTY);
                    setChanged();
                    return;
                }
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_CONTAINER;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_CONTAINER_EMPTIED || slot >= OUTPUT_START;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_INPUT -> isIngredient(level, stack);
            case SLOT_CONTAINER -> FluidUtil.getFluidContained(stack).isPresent();
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineSILEX");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SilexMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
        tag.putInt("solution", solution);
        tag.put("dissolved_item", dissolvedItem.saveOptional(registries));
        tag.put("dissolved_fluid", dissolvedFluid.saveOptional(registries));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
        solution = tag.getInt("solution");
        dissolvedItem = ItemStack.parseOptional(registries, tag.getCompound("dissolved_item"));
        dissolvedFluid = FluidStack.parseOptional(registries, tag.getCompound("dissolved_fluid"));
    }
}
