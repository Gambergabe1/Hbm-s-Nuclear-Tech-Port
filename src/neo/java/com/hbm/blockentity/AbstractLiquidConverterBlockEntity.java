package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.machine.ShownFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** The liquefactor and the solidifier: one tank behind glass and one slot for items. */
public abstract class AbstractLiquidConverterBlockEntity extends AbstractJobMachineBlockEntity implements ShownFluid.Holder {
    /** What goes in or comes out. */
    public static final int SLOT_ITEM = 1;
    public static final int UPGRADE_START = 2;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int TANK_CAPACITY = 24_000;

    private static final int MAX_POWER = 100_000;
    private static final int BASE_CONSUMPTION = 500;
    private static final int MAX_LEVEL = 3;
    /** At the top, at the bottom and at the middle of each side. */
    protected static final List<MachinePort> PORTS = List.of(
        new MachinePort(0, 4, 0, Direction.UP),
        new MachinePort(0, -1, 0, Direction.DOWN),
        new MachinePort(0, 1, -2, Direction.NORTH),
        new MachinePort(0, 1, 2, Direction.SOUTH),
        new MachinePort(2, 1, 0, Direction.EAST),
        new MachinePort(-2, 1, 0, Direction.WEST)
    );

    protected final HbmFluidTank tank;
    private final List<HbmFluidTank> tanks;
    private final ShownFluid shownFluid = new ShownFluid();
    private final int duration;

    protected AbstractLiquidConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int duration) {
        super(type, pos, blockState, SLOT_COUNT, MAX_POWER);
        this.duration = duration;
        tank = new HbmFluidTank(TANK_CAPACITY, this::isFluidUseful).setChangeListener(this::setChanged);
        tanks = List.of(tank);
    }

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final ShownFluid getShownFluid() {
        return shownFluid;
    }

    /** Runs the job with the upgrades in the machine and shows the result in the glass. */
    protected final void tickConversion() {
        List<ItemStack> upgrades = items.subList(UPGRADE_START, SLOT_COUNT);
        int speed = MachineUpgrades.SPEED.level(upgrades, MAX_LEVEL);
        int saving = MachineUpgrades.POWER.level(upgrades, MAX_LEVEL);
        maxProgress = duration - duration / 4 * speed;
        consumption = BASE_CONSUMPTION * (speed + 1) / (saving + 1);
        tickJob();
        if (shownFluid.update(tank.getFluid(), TANK_CAPACITY)) {
            syncToClients();
        }
    }

    /** Overdrive does nothing here. */
    public static boolean isUpgrade(ItemStack stack) {
        return MachineUpgrades.SPEED.matches(stack) || MachineUpgrades.POWER.matches(stack);
    }

    /** Whether the tank takes this. */
    protected boolean isFluidUseful(FluidStack fluid) {
        return true;
    }

    /** Whether the item slot takes this. */
    protected abstract boolean isIngredient(ItemStack stack);

    @Override
    public final boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_ITEM -> isIngredient(stack);
            default -> isUpgrade(stack);
        };
    }

    @Override
    protected final void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        shownFluid.save(tag, registries);
    }

    @Override
    protected final void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected final void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tank.load(registries, tag.getCompound("tank"));
        shownFluid.load(tag, registries);
    }
}
