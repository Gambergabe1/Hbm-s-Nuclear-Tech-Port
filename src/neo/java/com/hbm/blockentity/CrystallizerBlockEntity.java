package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.CrystallizerMenu;
import com.hbm.recipe.CrystallizingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CrystallizerBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_DRAIN = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_DRAINED = 4;
    public static final int UPGRADE_START = 5;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int MAX_POWER = 1_000_000;
    public static final int TANK_CAPACITY = 16_000;

    private static final int BASE_CONSUMPTION = 1_000;
    private static final int MAX_LEVEL = 6;
    /** Effectiveness upgrades never use more extra fluid than this. */
    private static final int MAX_EXTRA_FLUID = 500;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, this::isUseful).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    @Nullable
    private RecipeHolder<CrystallizingRecipe> recipe;
    private int requiredFluid;
    /** What the windows show; kept on the client too. */
    private FluidStack shownFluid = FluidStack.EMPTY;

    public CrystallizerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CRYSTALLIZER.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    public FluidStack getShownFluid() {
        return shownFluid;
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
        return level != null && level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CRYSTALLIZING_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().fluid().ingredient().test(fluid));
    }

    public static boolean isIngredient(@Nullable Level level, ItemStack stack) {
        return level != null && level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CRYSTALLIZING_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().ingredient().test(stack));
    }

    @Override
    public void serverTick() {
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank)) {
            setChanged();
        }
        FluidStack fluid = tank.getFluid();
        if (!FluidStack.isSameFluidSameComponents(fluid, shownFluid)) {
            shownFluid = fluid.copy();
            syncToClients();
        }
        ItemStack input = items.get(SLOT_INPUT);
        recipe = input.isEmpty() || fluid.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.CRYSTALLIZING_TYPE.get(), new CrystallizingRecipe.Input(input, fluid), level, recipe)
            .orElse(null);
        if (recipe != null) {
            applyUpgrades(recipe.value());
        }
        tickJob();
    }

    private List<ItemStack> upgrades() {
        return items.subList(UPGRADE_START, SLOT_COUNT);
    }

    private void applyUpgrades(CrystallizingRecipe recipe) {
        float duration = 1.0F;
        int extraFluid = 0;
        for (ItemStack upgrade : upgrades()) {
            duration *= Math.max(1.0F - MachineUpgrades.SPEED.level(List.of(upgrade), MAX_LEVEL) * 0.25F, 0.1F);
            if (MachineUpgrades.EFFECT.matches(upgrade)) {
                extraFluid += recipe.fluid().amount() * (MachineUpgrades.EFFECT.level(List.of(upgrade), MAX_LEVEL) + 2);
            }
        }
        maxProgress = Math.max(Math.round(recipe.duration() * Math.max(duration, 0.1F)), 1);
        requiredFluid = Math.min(recipe.fluid().amount() + Math.min(extraFluid, MAX_EXTRA_FLUID), TANK_CAPACITY);
        progressPerTick = 1 + 2 * MachineUpgrades.OVERDRIVE.level(upgrades(), MAX_LEVEL);
        consumption = (BASE_CONSUMPTION + 1_000 * MachineUpgrades.SPEED.level(upgrades(), MAX_LEVEL)) * progressPerTick;
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && tank.getFluidAmount() >= requiredFluid;
    }

    @Override
    protected boolean hasOutputSpace() {
        return canMergeResultIntoSlot(SLOT_OUTPUT, recipe.value().result());
    }

    /** With effectiveness upgrades, the ingredient sometimes lasts for another run. */
    @Override
    protected void finishJob() {
        tank.drain(requiredFluid, IFluidHandler.FluidAction.EXECUTE);
        mergeResultIntoSlot(SLOT_OUTPUT, recipe.value().result());
        if (level.random.nextFloat() >= MachineUpgrades.EFFECT.level(upgrades(), MAX_LEVEL) * 0.05F) {
            items.get(SLOT_INPUT).shrink(1);
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_DRAIN;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || slot == SLOT_DRAINED;
    }

    public static boolean isUpgrade(ItemStack stack) {
        return MachineUpgrades.SPEED.matches(stack) || MachineUpgrades.EFFECT.matches(stack) || MachineUpgrades.OVERDRIVE.matches(stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_INPUT -> isIngredient(level, stack);
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_OUTPUT, SLOT_DRAINED -> false;
            default -> isUpgrade(stack);
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.crystallizer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrystallizerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown_fluid", shownFluid.saveOptional(registries));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
        shownFluid = FluidStack.parseOptional(registries, tag.getCompound("shown_fluid"));
    }
}
