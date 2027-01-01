package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.SolderingStationMenu;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.recipe.SolderingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

public final class SolderingStationBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int INPUT_START = 1;
    public static final int INPUT_END = INPUT_START + SolderingRecipe.SLOTS;
    public static final int SLOT_OUTPUT = INPUT_END;
    public static final int UPGRADE_START = SLOT_OUTPUT + 1;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int TANK_CAPACITY = 8_000;

    private static final int IDLE_POWER = 2_000;
    /** The station stores power for this many ticks of its current job. */
    private static final int BUFFERED_TICKS = 20;
    private static final int MAX_LEVEL = 3;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, this::isUseful).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());

    @Nullable
    private SolderingRecipe recipe;
    /** Some recipes differ only in the fluid; this keeps the station from making the plain one while a fluid is in. */
    private boolean fluidRecipesOnly;
    /** What lies on the workbench; kept on the client too. */
    private ItemStack product = ItemStack.EMPTY;

    public SolderingStationBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_SOLDERING_STATION.get(), pos, blockState, SLOT_COUNT, SolderingRecipe.MAX_POWER * BUFFERED_TICKS);
    }

    public ItemStack getProduct() {
        return product;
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
        return level != null && level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.SOLDERING_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().fluid().filter(needed -> needed.ingredient().test(fluid)).isPresent());
    }

    @Override
    protected int option() {
        return fluidRecipesOnly ? 1 : 0;
    }

    public void toggleFluidRecipesOnly() {
        fluidRecipesOnly = !fluidRecipesOnly;
        setChanged();
    }

    private List<ItemStack> inputs() {
        return items.subList(INPUT_START, INPUT_END);
    }

    /** Of several recipes for the same items, one that uses the fluid in the tank comes first, then one without a fluid. */
    @Nullable
    private SolderingRecipe findRecipe() {
        if (inputs().stream().allMatch(ItemStack::isEmpty)) {
            return null;
        }
        return level.getRecipeManager()
            .getRecipesFor(HbmRecipeSerializers.SOLDERING_TYPE.get(), new AssemblerRecipe.Input(inputs()), level).stream()
            .map(RecipeHolder::value)
            .min(Comparator.comparingInt(found -> found.fluid().map(needed -> needed.test(tank.getFluid()) ? 0 : 2).orElse(1)))
            .orElse(null);
    }

    @Override
    public void serverTick() {
        recipe = findRecipe();
        List<ItemStack> upgrades = items.subList(UPGRADE_START, SLOT_COUNT);
        int speed = MachineUpgrades.SPEED.level(upgrades, MAX_LEVEL);
        int saving = MachineUpgrades.POWER.level(upgrades, MAX_LEVEL);
        ItemStack newProduct = ItemStack.EMPTY;
        int capacity = IDLE_POWER;
        if (recipe != null) {
            int duration = recipe.duration();
            int power = recipe.power();
            maxProgress = Math.clamp(duration - duration * speed / 6 + duration * saving / 3, 1, Short.MAX_VALUE);
            consumption = power + power * speed - power * saving / 6;
            capacity = Math.max(consumption, power) * BUFFERED_TICKS;
            newProduct = recipe.result();
        }
        // A change of job never throws away what is already stored.
        energyStorage.setCapacity(Math.max(capacity, energyStorage.getEnergyStored()));
        if (!ItemStack.isSameItemSameComponents(product, newProduct)) {
            product = newProduct.copyWithCount(1);
            syncToClients();
        }
        tickJob();
    }

    @Override
    protected boolean hasInputs() {
        if (recipe == null) {
            return false;
        }
        return recipe.fluid()
            .map(needed -> needed.test(tank.getFluid()))
            .orElse(!fluidRecipesOnly || tank.isEmpty());
    }

    @Override
    protected boolean hasOutputSpace() {
        return canMergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
    }

    @Override
    protected void finishJob() {
        int[] taken = recipe.findConsumption(inputs());
        if (taken == null) {
            return;
        }
        for (int i = 0; i < taken.length; i++) {
            items.get(INPUT_START + i).shrink(taken[i]);
        }
        recipe.fluid().ifPresent(used -> tank.drain(used.amount(), IFluidHandler.FluidAction.EXECUTE));
        mergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < INPUT_END;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT;
    }

    /** Whether any recipe uses the item in this group of slots. */
    public static boolean isIngredient(@Nullable Level level, int input, ItemStack stack) {
        return level != null && level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.SOLDERING_TYPE.get()).stream()
            .anyMatch(holder -> holder.value().groupOf(input).stream().anyMatch(sized -> sized.ingredient().test(stack)));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack);
        }
        if (slot >= UPGRADE_START) {
            return MachineUpgrades.isUpgrade(stack);
        }
        return slot != SLOT_OUTPUT && !liesElsewhere(slot, stack) && isIngredient(level, slot - INPUT_START, stack);
    }

    /** Keeps hoppers from filling a whole group of slots with one item. */
    private boolean liesElsewhere(int slot, ItemStack stack) {
        for (int other = INPUT_START; other < INPUT_END; other++) {
            if (other != slot && SolderingStationMenu.groupOf(other) == SolderingStationMenu.groupOf(slot) && ItemStack.isSameItemSameComponents(items.get(other), stack)) {
                return true;
            }
        }
        return false;
    }

    /** Sparks over the workbench. */
    @Override
    public void clientTick() {
        if (isActive() && level.getGameTime() % 20L == 0L) {
            Vec3i halves = AbstractMultiblockMachineBlock.rotate(new Vec3i(1, 0, 1), getBlockState().getValue(AbstractMultiblockMachineBlock.FACING));
            for (int i = 0; i < 3; i++) {
                level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    worldPosition.getX() + 0.5D + halves.getX() * 0.5D,
                    worldPosition.getY() + 1.125D,
                    worldPosition.getZ() + 0.5D + halves.getZ() * 0.5D,
                    (level.random.nextDouble() - 0.5D) * 2.0D, level.random.nextDouble(), (level.random.nextDouble() - 0.5D) * 2.0D
                );
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineSolderingStation");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SolderingStationMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("product", product.saveOptional(registries));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
        tag.putBoolean("fluid_recipes_only", fluidRecipesOnly);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
        fluidRecipesOnly = tag.getBoolean("fluid_recipes_only");
        product = ItemStack.parseOptional(registries, tag.getCompound("product"));
    }
}
