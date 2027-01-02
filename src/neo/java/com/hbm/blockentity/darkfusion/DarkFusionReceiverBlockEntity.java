package com.hbm.blockentity.darkfusion;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.darkfusion.LaserReceiver;
import com.hbm.machine.MachinePort;
import com.hbm.menu.LongData;
import com.hbm.menu.darkfusion.DarkFusionReceiverMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Turns a beam of sparks into energy. Nothing is stored: what nobody takes is lost. */
public final class DarkFusionReceiverBlockEntity extends AbstractCoreComponentBlockEntity implements LaserReceiver {
    public static final int TANK_CAPACITY = 64_000;
    public static final int ENERGY_PER_SPARK = 5_000;
    private static final float EXPLOSION_POWER = 2.5F;

    private final HbmFluidTank coolant = new HbmFluidTank(TANK_CAPACITY, fluid -> fluid.is(HbmFluids.CRYOGEL.fluidType().get())).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(coolant);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private long received;
    private long sparks;

    public DarkFusionReceiverBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.DFC_RECEIVER.get(), pos, blockState, 0, Integer.MAX_VALUE);
        energyStorage.setTransferRates(0, Integer.MAX_VALUE);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** A beam that hits anything but the front destroys the receiver. */
    @Override
    public void receiveLaser(long sparks, Direction travel) {
        if (travel.getOpposite() == facing()) {
            received += sparks;
            return;
        }
        Vec3 center = Vec3.atCenterOf(worldPosition);
        level.destroyBlock(worldPosition, false);
        level.explode(null, center.x, center.y, center.z, EXPLOSION_POWER, Level.ExplosionInteraction.BLOCK);
    }

    @Override
    public void serverTick() {
        sparks = received;
        received = 0L;
        long energy = (long) Math.min((double) sparks * ENERGY_PER_SPARK, Long.MAX_VALUE);
        if (energy <= Integer.MAX_VALUE) {
            energyStorage.setEnergyStored((int) energy);
            MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, energyStorage);
        } else {
            // More than one transfer can carry, so each side gets as much as there can be.
            for (MachinePort side : MachinePort.ALL_SIDES) {
                int offered = (int) Math.min(Integer.MAX_VALUE, energy);
                energyStorage.setEnergyStored(offered);
                MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, List.of(side), energyStorage);
                energy -= offered - energyStorage.getEnergyStored();
            }
        }
        setActive(sparks > 0L);
        if (sparks > 0L) {
            coolDown(coolant);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dfcReceiver");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DarkFusionReceiverMenu(containerId, inventory, this, menuData, LongData.sending(() -> sparks));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("coolant", coolant.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        coolant.load(registries, tag.getCompound("coolant"));
    }
}
