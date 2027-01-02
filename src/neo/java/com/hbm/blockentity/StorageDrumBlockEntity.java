package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.machine.MachinePort;
import com.hbm.menu.StorageDrumMenu;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.recipe.WasteDecayingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmRecipeSerializers;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Nuclear waste decays in here. It gives off liquid and gaseous waste, and if there is no room for them, radiation leaks. */
public final class StorageDrumBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_COUNT = 24;
    public static final int TANK_CAPACITY = 16_000;
    private static final int EXPORT_INTERVAL = 10;
    private static final int RADIATION_INTERVAL = 20;
    private static final double RADIATION_RANGE = 32.0D;
    private static final float RADS_PER_OVERFLOW = 0.5F;
    /** Neutron radiation of irradiated items halves every ten seconds. */
    private static final float NEUTRON_DECAY = 0.9965402628F;
    private static final float NEGLIGIBLE_RADS = 0.001F;

    private final HbmFluidTank liquid = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final HbmFluidTank gas = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(liquid, gas);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(), tanks);

    public StorageDrumBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_STORAGE_DRUM.get(), pos, blockState, SLOT_COUNT, 0);
    }

    public static boolean accepts(@Nullable Level level, ItemStack stack) {
        return stack.has(HbmDataComponents.ITEM_RADIATION) || level != null && level.getRecipeManager()
            .getAllRecipesFor(HbmRecipeSerializers.WASTE_DECAYING_TYPE.get()).stream().anyMatch(holder -> holder.value().ingredient().test(stack));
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
        int liquidWaste = 0;
        int gasWaste = 0;
        float rads = 0.0F;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            rads += HbmDataMaps.hazards(stack).radiation() + stack.getOrDefault(HbmDataComponents.ITEM_RADIATION, 0.0F);
            WasteDecayingRecipe recipe = level.getRecipeManager()
                .getRecipeFor(HbmRecipeSerializers.WASTE_DECAYING_TYPE.get(), new SingleRecipeInput(stack), level)
                .map(holder -> holder.value())
                .orElse(null);
            if (recipe == null) {
                calmDown(stack);
            } else if (level.random.nextInt(recipe.duration()) == 0) {
                items.set(slot, recipe.result().copy());
                liquidWaste += recipe.liquid();
                gasWaste += recipe.gas();
                setChanged();
            }
        }
        store(liquid, HbmFluids.WASTEFLUID.source().get(), liquidWaste);
        store(gas, HbmFluids.WASTEGAS.source().get(), gasWaste);
        if (level.getGameTime() % EXPORT_INTERVAL == 0L) {
            MachinePort.pushFluid(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, liquid);
            MachinePort.pushFluid(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, gas);
        }
        if (rads > 0.0F && level.getGameTime() % RADIATION_INTERVAL == 0L) {
            HbmEffectUtil.radiate((ServerLevel) level, worldPosition.getCenter(), RADIATION_RANGE, rads, 0.0F);
        }
    }

    private void store(HbmFluidTank tank, Fluid waste, int amount) {
        if (amount > 0) {
            int stored = tank.fill(new FluidStack(waste, amount), IFluidHandler.FluidAction.EXECUTE);
            if (stored < amount) {
                ChunkRadiation.increase((ServerLevel) level, worldPosition, (amount - stored) * RADS_PER_OVERFLOW, Float.MAX_VALUE);
            }
        }
    }

    private void calmDown(ItemStack stack) {
        Float neutrons = stack.get(HbmDataComponents.ITEM_RADIATION);
        if (neutrons != null) {
            float left = neutrons * NEUTRON_DECAY;
            if (left < NEGLIGIBLE_RADS) {
                stack.remove(HbmDataComponents.ITEM_RADIATION);
            } else {
                stack.set(HbmDataComponents.ITEM_RADIATION, left);
            }
            setChanged();
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    /** What still decays stays in. */
    @Override
    protected boolean canExtract(int slot) {
        return !accepts(level, items.get(slot));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(level, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.storageDrum");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new StorageDrumMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("liquid", liquid.save(registries, new CompoundTag()));
        tag.put("gas", gas.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        liquid.load(registries, tag.getCompound("liquid"));
        gas.load(registries, tag.getCompound("gas"));
    }
}
