package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.machine.ShownFluid;
import com.hbm.menu.MixerMenu;
import com.hbm.recipe.MixingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Mixes up to two fluids and an item into another fluid. The player chooses the recipe. */
public final class MixerBlockEntity extends AbstractJobMachineBlockEntity implements ShownFluid.Holder {
    public static final int SLOT_INPUT = 1;
    public static final int UPGRADE_START = 2;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int INPUT_CAPACITY = 16_000;
    public static final int OUTPUT_CAPACITY = 24_000;

    private static final int MAX_POWER = 10_000;
    private static final int BASE_CONSUMPTION = 50;
    private static final int MAX_LEVEL = 3;
    private static final int PUMP_INTERVAL = 10;
    private static final List<MachinePort> PORTS = Stream.concat(Stream.of(Direction.DOWN), Direction.Plane.HORIZONTAL.stream())
        .map(side -> new MachinePort(side.getNormal(), side))
        .toList();

    private final List<HbmFluidTank> inputs = List.of(inputTank(0), inputTank(1));
    private final HbmFluidTank output = new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(inputs.get(0), inputs.get(1), output);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(inputs, List.of(output));
    private final ShownFluid shownFluid = new ShownFluid();

    @Nullable
    private ResourceLocation selected;

    public MixerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_MIXER.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    /** Takes only what the chosen recipe needs there, and that replaces whatever an earlier recipe left behind. */
    private HbmFluidTank inputTank(int index) {
        return new HbmFluidTank(INPUT_CAPACITY, fluid -> {
            MixingRecipe recipe = getRecipe();
            return recipe != null && index < recipe.fluidIngredients().size() && recipe.fluidIngredients().get(index).ingredient().test(fluid);
        }).setRemainder(Integer.MAX_VALUE).setChangeListener(this::setChanged);
    }

    /** All recipes in the order in which the player goes through them; the same on both sides. */
    public static List<RecipeHolder<MixingRecipe>> recipes(@Nullable Level level) {
        return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.MIXING_TYPE.get()).stream()
            .sorted(Comparator.comparing(RecipeHolder::id))
            .toList();
    }

    @Nullable
    private MixingRecipe getRecipe() {
        return selected == null || level == null ? null : level.getRecipeManager().byKey(selected)
            .map(RecipeHolder::value)
            .filter(MixingRecipe.class::isInstance)
            .map(MixingRecipe.class::cast)
            .orElse(null);
    }

    private int selectedNumber() {
        List<RecipeHolder<MixingRecipe>> recipes = recipes(level);
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).id().equals(selected)) {
                return i + 1;
            }
        }
        return 0;
    }

    /** The place of the chosen recipe in the list, starting with 1, or 0 for none. */
    @Override
    protected int option() {
        return selected == null ? 0 : selectedNumber();
    }

    /** Goes through the recipes and then through having none. */
    public void cycleRecipe(int steps) {
        List<RecipeHolder<MixingRecipe>> recipes = recipes(level);
        int number = Math.floorMod(selectedNumber() + steps, recipes.size() + 1);
        selected = number == 0 ? null : recipes.get(number - 1).id();
        progress = 0;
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

    @Override
    public ShownFluid getShownFluid() {
        return shownFluid;
    }

    @Override
    public void serverTick() {
        MixingRecipe recipe = getRecipe();
        if (recipe != null) {
            List<ItemStack> upgrades = items.subList(UPGRADE_START, SLOT_COUNT);
            int speed = MachineUpgrades.SPEED.level(upgrades, MAX_LEVEL);
            int saving = MachineUpgrades.POWER.level(upgrades, MAX_LEVEL);
            int overdrive = MachineUpgrades.OVERDRIVE.level(upgrades, MAX_LEVEL);
            consumption = BASE_CONSUMPTION * (speed + 1) * (overdrive * 3 + 1) / (saving + 1);
            maxProgress = Math.max((recipe.duration() - recipe.duration() * speed / 4) / (overdrive + 1), 1);
        }
        tickJob();
        if (shownFluid.update(output.getFluid(), OUTPUT_CAPACITY)) {
            syncToClients();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, output);
        }
    }

    @Override
    protected boolean hasInputs() {
        MixingRecipe recipe = getRecipe();
        if (recipe == null || !recipe.ingredient().map(needed -> needed.test(items.get(SLOT_INPUT))).orElse(true)) {
            return false;
        }
        for (int i = 0; i < recipe.fluidIngredients().size(); i++) {
            if (!recipe.fluidIngredients().get(i).test(inputs.get(i).getFluid())) {
                return false;
            }
        }
        return true;
    }

    /** What stays in the output tank when the product comes in; another fluid is flushed. */
    private int keptAmount(FluidStack product) {
        return FluidStack.isSameFluidSameComponents(output.getFluid(), product) ? output.getFluidAmount() : 0;
    }

    @Override
    protected boolean hasOutputSpace() {
        FluidStack product = getRecipe().result();
        return keptAmount(product) + product.getAmount() <= OUTPUT_CAPACITY;
    }

    @Override
    protected void finishJob() {
        MixingRecipe recipe = getRecipe();
        for (int i = 0; i < recipe.fluidIngredients().size(); i++) {
            inputs.get(i).drain(recipe.fluidIngredients().get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        recipe.ingredient().ifPresent(used -> items.get(SLOT_INPUT).shrink(used.count()));
        FluidStack product = recipe.result();
        output.setFluid(product.copyWithAmount(keptAmount(product) + product.getAmount()));
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_INPUT;
    }

    /** An ingredient of an earlier recipe may leave. */
    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_INPUT && !isIngredient(getRecipe(), items.get(slot));
    }

    public static boolean isIngredient(@Nullable MixingRecipe recipe, ItemStack stack) {
        return recipe != null && recipe.ingredient().filter(needed -> needed.ingredient().test(stack)).isPresent();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_INPUT -> isIngredient(getRecipe(), stack);
            default -> MachineUpgrades.isUpgrade(stack);
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineMixer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MixerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        shownFluid.save(tag, registries);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < inputs.size(); i++) {
            tag.put("input" + i, inputs.get(i).save(registries, new CompoundTag()));
        }
        tag.put("output", output.save(registries, new CompoundTag()));
        if (selected != null) {
            tag.putString("recipe", selected.toString());
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < inputs.size(); i++) {
            inputs.get(i).load(registries, tag.getCompound("input" + i));
        }
        output.load(registries, tag.getCompound("output"));
        selected = tag.contains("recipe") ? ResourceLocation.tryParse(tag.getString("recipe")) : null;
        shownFluid.load(tag, registries);
    }
}
