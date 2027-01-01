package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.HbmFluidTraits;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.FluidTankMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Stores 256 buckets. Its mode says whether pipes may fill it, whether it pumps into them, both or neither. */
public final class FluidTankBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 0;
    public static final int SLOT_DRAINED = 1;
    public static final int SLOT_FILL = 2;
    public static final int SLOT_FILLED = 3;
    public static final int SLOT_COUNT = 4;
    public static final int TANK_CAPACITY = 256_000;
    public static final int MODE_COUNT = 4;

    private static final int MODE_INPUT = 0;
    private static final int MODE_BUFFER = 1;
    private static final int MODE_OUTPUT = 2;
    private static final int PUMP_INTERVAL = 10;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(1, 0, -2, Direction.NORTH),
        new MachinePort(-1, 0, -2, Direction.NORTH),
        new MachinePort(1, 0, 2, Direction.SOUTH),
        new MachinePort(-1, 0, 2, Direction.SOUTH)
    );

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new PipeView();
    private int mode;
    /** What the label on the tank says; known to clients too. */
    private FluidStack shownFluid = FluidStack.EMPTY;

    public FluidTankBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_FLUIDTANK.get(), pos, blockState, SLOT_COUNT, 0);
    }

    public FluidStack getShownFluid() {
        return shownFluid;
    }

    public void cycleMode() {
        mode = (mode + 1) % MODE_COUNT;
        setChanged();
    }

    @Override
    protected int option() {
        return mode;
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
        boolean changed = emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank);
        changed |= fillContainerSlot(SLOT_FILL, SLOT_FILLED, tank);
        if (changed) {
            setChanged();
        }
        if (HbmFluidTraits.getContainerReaction(tank.getFluid(), HbmFluidTraits.ContainerMaterial.STEEL) == HbmFluidTraits.ContainerReaction.EXPLODES) {
            level.destroyBlock(worldPosition, false);
            level.explode(
                null, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, 5.0F, true, Level.ExplosionInteraction.TNT
            );
            return;
        }
        if (!FluidStack.isSameFluidSameComponents(tank.getFluid(), shownFluid)) {
            shownFluid = tank.getFluid().copy();
            syncToClients();
        }
        if ((mode == MODE_BUFFER || mode == MODE_OUTPUT) && level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, tank);
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_DRAIN || slot == SLOT_FILL;
    }

    @Override
    protected boolean canExtract(int slot) {
        return !canInsert(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_FILL -> FluidContainerSlot.hasFluidHandler(stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.fluidtank");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FluidTankMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown_fluid", shownFluid.saveOptional(registries));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("mode", mode);
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        mode = Math.floorMod(tag.getInt("mode"), MODE_COUNT);
        tank.load(registries, tag.getCompound("tank"));
        shownFluid = FluidStack.parseOptional(registries, tag.getCompound("shown_fluid"));
    }

    /** The tank as pipes see it, which depends on the mode. */
    private final class PipeView implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return mode == MODE_INPUT || mode == MODE_BUFFER ? tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return mode == MODE_BUFFER || mode == MODE_OUTPUT ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return mode == MODE_BUFFER || mode == MODE_OUTPUT ? tank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }
}
