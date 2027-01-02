package com.hbm.blockentity.reactor;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.menu.LongData;
import com.hbm.menu.ReactorControlMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.function.ToIntFunction;

/** Shows and controls the reactor that a sensor in it has been used on. */
public final class ReactorControlBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_SENSOR = 0;
    public static final int SLOT_COUNT = 1;
    /** The menu option holds the steam grade, and these. */
    public static final int FLAG_ON = AbstractReactorBlockEntity.FLAG_ON;
    public static final int FLAG_AUTO = 8;
    public static final int FLAG_LINKED = 16;

    private static final int MAX_SIGNAL = 15;

    private boolean auto;
    private boolean powered;
    private int signal;

    public ReactorControlBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CONTROLLER.get(), pos, blockState, SLOT_COUNT, 0);
    }

    /** Null if there is no sensor or no working reactor where it has been used. */
    @Nullable
    public AbstractReactorBlockEntity reactor() {
        BlockPos target = items.get(SLOT_SENSOR).get(HbmDataComponents.LINKED_POS);
        if (target == null || level == null || !level.isLoaded(target) || !(level.getBlockEntity(target) instanceof AbstractReactorBlockEntity reactor)) {
            return null;
        }
        return reactor instanceof LargeReactorBlockEntity large && !large.isComplete() ? null : reactor;
    }

    private long read(ToIntFunction<AbstractReactorBlockEntity> value) {
        AbstractReactorBlockEntity reactor = reactor();
        return reactor == null ? 0L : value.applyAsInt(reactor);
    }

    /** In the order in which {@link ReactorControlMenu} reads them; the tanks come last, each with its capacity. */
    private LongData numbers() {
        return LongData.sending(
            () -> read(AbstractReactorBlockEntity::getCoreHeat), () -> read(AbstractReactorBlockEntity::getHullHeat),
            () -> read(AbstractReactorBlockEntity::getRods), () -> read(AbstractReactorBlockEntity::getFuelPercent),
            () -> amount(AbstractReactorBlockEntity.TANK_WATER), () -> capacity(AbstractReactorBlockEntity.TANK_WATER),
            () -> amount(AbstractReactorBlockEntity.TANK_COOLANT), () -> capacity(AbstractReactorBlockEntity.TANK_COOLANT),
            () -> amount(AbstractReactorBlockEntity.TANK_STEAM), () -> capacity(AbstractReactorBlockEntity.TANK_STEAM)
        );
    }

    private long amount(int tank) {
        return read(reactor -> reactor.getTank(tank).getFluidAmount());
    }

    private long capacity(int tank) {
        return read(reactor -> reactor.getTank(tank).getCapacity());
    }

    @Override
    protected int option() {
        AbstractReactorBlockEntity reactor = reactor();
        int flags = auto ? FLAG_AUTO : 0;
        return reactor == null ? flags : flags | FLAG_LINKED | reactor.getGrade().ordinal() | (reactor.isOn() ? FLAG_ON : 0);
    }

    public void toggleAuto() {
        auto = !auto;
        setChanged();
    }

    /** A new redstone signal switches the reactor on or off. */
    public void setPowered(boolean powered) {
        if (this.powered == powered) {
            return;
        }
        this.powered = powered;
        setChanged();
        AbstractReactorBlockEntity reactor = powered ? reactor() : null;
        if (reactor != null) {
            reactor.setOn(!reactor.isOn());
        }
    }

    /** What a comparator reads: the heat of the core. */
    public int getSignal() {
        return signal;
    }

    @Override
    public void serverTick() {
        AbstractReactorBlockEntity reactor = reactor();
        int newSignal = reactor == null ? 0 : Mth.ceil((double) reactor.getCoreHeat() * MAX_SIGNAL / AbstractReactorBlockEntity.MAX_CORE_HEAT);
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (auto && reactor != null && reactor.isOn() && reactor.getFuelPercent() > 0 && isInDanger(reactor)) {
            reactor.setOn(false);
        }
    }

    private static boolean isInDanger(AbstractReactorBlockEntity reactor) {
        return reactor.getTank(AbstractReactorBlockEntity.TANK_WATER).getFluidAmount() < AbstractReactorBlockEntity.LOW_FLUID
            || reactor.getTank(AbstractReactorBlockEntity.TANK_COOLANT).getFluidAmount() < AbstractReactorBlockEntity.LOW_FLUID
            || reactor.getCoreHeat() > AbstractReactorBlockEntity.CRITICAL_CORE_HEAT;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.is(HbmItems.REACTOR_SENSOR);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reactorControl");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ReactorControlMenu(containerId, inventory, this, menuData, numbers());
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("auto", auto);
        tag.putBoolean("powered", powered);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        auto = tag.getBoolean("auto");
        powered = tag.getBoolean("powered");
    }
}
