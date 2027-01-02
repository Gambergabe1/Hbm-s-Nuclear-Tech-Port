package com.hbm.blockentity.reactor;

import com.hbm.blockentity.BreederBlockEntity;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.SmallReactorMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.reactor.FuelRod;
import com.hbm.reactor.SideBlock;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/** Holds twelve rods, which burn faster the more of them stand side by side. Its open middle reacts to what is next to it. */
public final class SmallReactorBlockEntity extends AbstractReactorBlockEntity {
    public static final int ROD_SLOTS = 12;
    public static final int SLOT_WATER_IN = 12;
    public static final int SLOT_WATER_OUT = 13;
    public static final int SLOT_COOLANT_IN = 14;
    public static final int SLOT_COOLANT_OUT = 15;
    public static final int SLOT_COUNT = 16;
    public static final int WATER_CAPACITY = 32_000;
    public static final int COOLANT_CAPACITY = 16_000;
    public static final int STEAM_CAPACITY = 8_000;

    /** Which rods stand next to each other. */
    private static final int[][] NEIGHBOURS = {{1, 5}, {0, 6}, {3, 7}, {2, 4, 8}, {3, 9}, {0, 6, 10}, {1, 5, 11}, {2, 8}, {3, 7, 9}, {4, 8}, {5, 11}, {6, 10}};
    private static final double STEAM_PER_TICK = STEAM_CAPACITY / 50.0D;
    private static final int WATER_PER_COOLANT = 5;
    private static final int SYNC_INTERVAL = 10;
    private static final float EXPLOSION = 18.0F;
    private static final float MELTDOWN_RADIATION = 1_000.0F;
    /** Pipes connect at the bottom and at the top. */
    private static final List<MachinePort> PORTS = ports();

    private boolean on;
    private double decay;
    private double coreFactor;
    private double hullFactor;
    private double steamFactor;
    private int shownCoreHeat;

    public SmallReactorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_REACTOR_SMALL.get(), pos, blockState, SLOT_COUNT, WATER_CAPACITY, COOLANT_CAPACITY, STEAM_CAPACITY);
    }

    private static List<MachinePort> ports() {
        List<MachinePort> ports = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            ports.add(new MachinePort(side.getNormal(), side));
            ports.add(new MachinePort(side.getNormal().above(2), side));
        }
        return List.copyOf(ports);
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public void setOn(boolean on) {
        if (this.on != on) {
            this.on = on;
            setChanged();
            syncToClients();
        }
    }

    @Override
    public void serverTick() {
        emptyContainerSlot(SLOT_WATER_IN, SLOT_WATER_OUT, water);
        emptyContainerSlot(SLOT_COOLANT_IN, SLOT_COOLANT_OUT, coolant);
        moveRods();
        int rodCount = countRods();
        lookAround();
        if (rods == MAX_RODS) {
            for (int slot = 0; slot < ROD_SLOTS; slot++) {
                burn(slot);
            }
        }
        cool(hullFactor);
        boil(STEAM_PER_TICK * steamFactor);
        setActive(coreHeat > 0);
        if (isOverheated()) {
            BlockPos pos = worldPosition;
            meltDown((ServerLevel) level, EXPLOSION, MELTDOWN_RADIATION, 2.0F * MELTDOWN_RADIATION,
                () -> level.setBlockAndUpdate(pos, HbmBlocks.BLOCK_CORIUM_COBBLE.get().defaultBlockState()));
            return;
        }
        if (rods > 0 && rodCount > 0 && coreHeat > 0 && !isContained()) {
            float share = (float) coreHeat / MAX_CORE_HEAT;
            radiate(share, share);
        }
        MachinePort.pushFluid(level, worldPosition, Direction.NORTH, PORTS, steam);
        if (coreHeat != shownCoreHeat && level.getGameTime() % SYNC_INTERVAL == 0) {
            shownCoreHeat = coreHeat;
            syncToClients();
        }
        setChanged();
    }

    private void moveRods() {
        int target = on ? MAX_RODS : 0;
        if (rods == target) {
            return;
        }
        if (rods == MAX_RODS - target) {
            level.playSound(null, worldPosition, HbmSoundEvents.BLOCK_REACTOR_START, SoundSource.BLOCKS, 1.0F, 0.75F);
        }
        rods += on ? 1 : -1;
        if (rods == target) {
            level.playSound(null, worldPosition, HbmSoundEvents.BLOCK_REACTOR_STOP, SoundSource.BLOCKS, 1.0F, 1.0F);
            syncToClients();
        }
    }

    /** The server only tells where the rods start and end. */
    @Override
    public void clientTick() {
        rods = Mth.clamp(rods + (on ? 1 : -1), 0, MAX_RODS);
    }

    private int countRods() {
        int count = 0;
        for (int slot = 0; slot < ROD_SLOTS; slot++) {
            if (FuelRod.of(items.get(slot)) != null) {
                count++;
            }
        }
        return count;
    }

    private void burn(int slot) {
        ItemStack stack = items.get(slot);
        FuelRod rod = FuelRod.of(stack);
        if (rod == null) {
            return;
        }
        int neighbours = 1;
        for (int neighbour : NEIGHBOURS[slot]) {
            if (FuelRod.of(items.get(neighbour)) != null) {
                neighbours++;
            }
        }
        int times = neighbours * (int) decay;
        coreHeat += times * (int) (rod.heat() * coreFactor);
        int used = FuelRod.used(stack) + times;
        if (used > rod.life()) {
            items.set(slot, new ItemStack(rod.depleted(), stack.getCount()));
        } else {
            stack.set(HbmDataComponents.REACTOR_ROD_USE, used);
        }
    }

    /** Finds out what the blocks at the sides do to the reactor. */
    private void lookAround() {
        decay = 1.0D;
        coreFactor = 1.0D;
        hullFactor = 1.0D;
        steamFactor = 1.0D;
        BlockPos middle = worldPosition.above();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos pos = middle.relative(side);
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            SideBlock block = SideBlock.of(state);
            if (block != null) {
                use(block);
            } else if (!isShielding(state) && level.isLoaded(pos.relative(side)) && reactorAt(pos.relative(side)) instanceof SmallReactorBlockEntity other && other.rods == MAX_RODS) {
                decay += other.countRods() / 2.0D;
            }
            if (hullHeat > 0 && reactorAt(pos) instanceof BreederBlockEntity breeder) {
                breeder.heatUp(hullHeat * 4 / MAX_HULL_HEAT + 1);
            }
        }
    }

    private BlockEntity reactorAt(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.machineAt(level, state, pos) : null;
    }

    private void use(SideBlock block) {
        decay += block.decay();
        coreFactor *= block.coreHeat();
        hullFactor *= block.hullHeat();
        steamFactor *= block.steam();
        if (block.water() > 0) {
            water.fill(new FluidStack(Fluids.WATER, block.water()), IFluidHandler.FluidAction.EXECUTE);
        }
        int made = block.coolant();
        if (made > 0 && water.getFluidAmount() >= made * WATER_PER_COOLANT && coolant.getSpace() >= made) {
            water.drain(made * WATER_PER_COOLANT, IFluidHandler.FluidAction.EXECUTE);
            coolant.fill(new FluidStack(HbmFluids.COOLANT.source().get(), made), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Whether nothing gets out of its open sides. */
    private boolean isContained() {
        return Direction.Plane.HORIZONTAL.stream().map(side -> level.getBlockState(worldPosition.above().relative(side)))
            .allMatch(state -> isShielding(state) || state.getFluidState().is(FluidTags.WATER));
    }

    /** Whether one can see its glow. */
    public boolean isSubmerged() {
        return level != null && Direction.Plane.HORIZONTAL.stream().anyMatch(side -> level.getFluidState(worldPosition.above().relative(side)).is(FluidTags.WATER));
    }

    @Override
    public int getFuelPercent() {
        long life = 0L;
        long used = 0L;
        for (int slot = 0; slot < ROD_SLOTS; slot++) {
            FuelRod rod = FuelRod.of(items.get(slot));
            if (rod != null) {
                life += rod.life();
                used += FuelRod.used(items.get(slot));
            }
        }
        return life == 0L ? 0 : (int) Math.max(0L, (life - used) * 100L / life);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < ROD_SLOTS || slot == SLOT_WATER_IN || slot == SLOT_COOLANT_IN;
    }

    /** Rods stay until they are used up. */
    @Override
    protected boolean canExtract(int slot) {
        return slot < ROD_SLOTS ? FuelRod.of(items.get(slot)) == null : slot == SLOT_WATER_OUT || slot == SLOT_COOLANT_OUT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < ROD_SLOTS ? FuelRod.of(stack) != null : FluidContainerSlot.hasFluidHandler(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reactorSmall");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SmallReactorMenu(containerId, inventory, this, menuData, numbers());
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveClientData(tag, registries);
        tag.putBoolean("on", on);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveTankData(tag, registries);
        tag.putBoolean("on", on);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        on = tag.getBoolean("on");
    }
}
