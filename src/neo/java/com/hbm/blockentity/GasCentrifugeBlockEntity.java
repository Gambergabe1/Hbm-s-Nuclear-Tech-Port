package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.GasCentrifugeMenu;
import com.hbm.recipe.GasCentrifugeRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class GasCentrifugeBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_ENRICHING_UPGRADE = 1;
    public static final int SLOT_UPGRADE = 2;
    public static final int SLOT_DRAIN = 3;
    public static final int SLOT_DRAINED = 4;
    public static final int OUTPUT_START = 5;
    public static final int SLOT_COUNT = OUTPUT_START + GasCentrifugeRecipe.MAX_RESULTS;
    public static final int MAX_POWER = 100_000;
    public static final int TANK_CAPACITY = 16_000;

    private static final int DURATION = 200;
    private static final int BASE_CONSUMPTION = 200;
    private static final int MAX_SPEED = 9;
    private static final int MAX_LEVEL = 3;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, this::isProcessable).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    @Nullable
    private GasCentrifugeRecipe recipe;

    public GasCentrifugeBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_GASCENT.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** The recipe for a fluid; machines with the enriching upgrade fall back to the normal one. */
    @Nullable
    private GasCentrifugeRecipe findRecipe(FluidStack fluid, boolean enriching) {
        if (level == null || fluid.isEmpty()) {
            return null;
        }
        GasCentrifugeRecipe found = level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.GAS_CENTRIFUGING_TYPE.get(), new GasCentrifugeRecipe.Input(fluid, enriching), level)
            .map(holder -> holder.value())
            .orElse(null);
        return found == null && enriching ? findRecipe(fluid, false) : found;
    }

    private boolean isProcessable(FluidStack fluid) {
        return findRecipe(fluid, true) != null;
    }

    @Override
    public void serverTick() {
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank)) {
            setChanged();
        }
        recipe = findRecipe(tank.getFluid(), items.get(SLOT_ENRICHING_UPGRADE).is(HbmItems.UPGRADE_GC_SPEED.get()));
        applyUpgrades();
        tickJob();
    }

    private void applyUpgrades() {
        List<ItemStack> upgrades = items.subList(SLOT_UPGRADE, SLOT_UPGRADE + 1);
        int speed = MachineUpgrades.SPEED.level(upgrades, MAX_SPEED);
        int power = MachineUpgrades.POWER.level(upgrades, MAX_LEVEL);
        int overdrive = MachineUpgrades.OVERDRIVE.level(upgrades, MAX_LEVEL);
        consumption = BASE_CONSUMPTION * (1 + speed) * (3 * overdrive + 1) / (1 + power);
        int duration = DURATION * (2 + power) / 2;
        duration -= duration * speed / 10;
        maxProgress = Math.max(1, duration / (overdrive + 1));
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && recipe.fluid().test(tank.getFluid());
    }

    /** Any of the results may come next, so all of them need space. */
    @Override
    protected boolean hasOutputSpace() {
        for (int i = 0; i < recipe.results().size(); i++) {
            if (!canMergeResultIntoSlot(OUTPUT_START + i, recipe.results().get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void finishJob() {
        tank.drain(recipe.fluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        int picked = recipe.pickResult(level.random);
        mergeResultIntoSlot(OUTPUT_START + picked, recipe.results().get(picked));
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAIN;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= SLOT_DRAINED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_ENRICHING_UPGRADE -> stack.is(HbmItems.UPGRADE_GC_SPEED.get());
            case SLOT_UPGRADE -> MachineUpgrades.isUpgrade(stack);
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.gasCentrifuge");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new GasCentrifugeMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
    }
}
