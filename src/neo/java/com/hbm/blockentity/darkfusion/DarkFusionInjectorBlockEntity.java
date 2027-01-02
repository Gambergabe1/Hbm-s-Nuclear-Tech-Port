package com.hbm.blockentity.darkfusion;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.darkfusion.DarkFusionFuel;
import com.hbm.machine.ShownFluid;
import com.hbm.menu.darkfusion.DarkFusionInjectorMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Sends two fuels to the core in front of it. */
public final class DarkFusionInjectorBlockEntity extends AbstractCoreComponentBlockEntity {
    public static final int TANK_CAPACITY = 2_560_000;

    private final HbmFluidTank first = new HbmFluidTank(TANK_CAPACITY, fluid -> accepts(0, fluid)).setChangeListener(this::setChanged);
    private final HbmFluidTank second = new HbmFluidTank(TANK_CAPACITY, fluid -> accepts(1, fluid)).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(first, second);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private final List<ShownFluid> shownFuels = List.of(new ShownFluid(), new ShownFluid());

    public DarkFusionInjectorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.DFC_INJECTOR.get(), pos, blockState, 0, 0);
    }

    /** A second fuel goes into the other tank. */
    private boolean accepts(int index, FluidStack fluid) {
        FluidStack own = tanks.get(index).getFluid();
        return own.isEmpty()
            ? DarkFusionFuel.of(fluid) != null && !FluidStack.isSameFluidSameComponents(tanks.get(1 - index).getFluid(), fluid)
            : FluidStack.isSameFluidSameComponents(own, fluid);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    public List<ShownFluid> getShownFuels() {
        return shownFuels;
    }

    @Override
    public void serverTick() {
        boolean changed = false;
        for (int i = 0; i < tanks.size(); i++) {
            changed |= shownFuels.get(i).update(tanks.get(i).getFluid(), TANK_CAPACITY);
        }
        if (changed) {
            syncToClients();
        }
        int length = 0;
        for (int distance = 1; distance <= CORE_RANGE; distance++) {
            BlockPos pos = worldPosition.relative(facing(), distance);
            if (!level.isLoaded(pos)) {
                break;
            }
            if (level.getBlockEntity(pos) instanceof DarkFusionCoreBlockEntity core) {
                tanks.forEach(core::injectFuel);
                length = distance;
                break;
            }
            if (!level.getBlockState(pos).isAir()) {
                break;
            }
        }
        setBeam(length);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dfcInjector");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DarkFusionInjectorMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveClientData(tag, registries);
        for (int i = 0; i < shownFuels.size(); i++) {
            CompoundTag shown = new CompoundTag();
            shownFuels.get(i).save(shown, registries);
            tag.put("shown" + i, shown);
        }
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < tanks.size(); i++) {
            tag.put("fuel" + i, tanks.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        for (int i = 0; i < tanks.size(); i++) {
            tanks.get(i).load(registries, tag.getCompound("fuel" + i));
            shownFuels.get(i).load(tag.getCompound("shown" + i), registries);
        }
    }
}
