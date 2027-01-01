package com.hbm.blockentity.heater;

import java.util.List;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.heater.HeatExchangerMenu;
import com.hbm.recipe.HeatExchangeRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Runs {@link HeatExchangeRecipe heat exchange recipes}, as often at once and as rarely as the player set it. */
public final class HeatExchangerBlockEntity extends AbstractHeaterBlockEntity {
    public static final int VALUE_HOT = FIRST_OWN_VALUE;
    public static final int VALUE_COLD = FIRST_OWN_VALUE + 2;
    public static final int VALUE_CYCLES = FIRST_OWN_VALUE + 4;
    public static final int VALUE_DELAY = FIRST_OWN_VALUE + 5;
    public static final int VALUES = FIRST_OWN_VALUE + 6;
    public static final int TANK_CAPACITY = 32_000;
    public static final int MAX_SETTING = 99_999;
    private static final int REMAINDER = 100;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(-1, 0, -2, Direction.NORTH), new MachinePort(1, 0, -2, Direction.NORTH),
        new MachinePort(-1, 0, 2, Direction.SOUTH), new MachinePort(1, 0, 2, Direction.SOUTH)
    );

    private final HbmFluidTank hot = new HbmFluidTank(TANK_CAPACITY, fluid -> HeatExchangeRecipe.find(level, fluid) != null)
        .setRemainder(REMAINDER).setChangeListener(this::setChanged);
    private final HbmFluidTank cold = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(hot), List.of(cold));
    private int cycles = TANK_CAPACITY;
    private int delay = 1;

    public HeatExchangerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEATER_HEATEX.get(), pos, blockState, 0);
    }

    public void setCycles(int cycles) {
        this.cycles = Math.clamp(cycles, 1, MAX_SETTING);
        setChanged();
    }

    public void setDelay(int delay) {
        this.delay = Math.clamp(delay, 1, MAX_SETTING);
        setChanged();
    }

    @Override
    protected void serverTick() {
        heat = (int) (heat * 0.999D);
        if (level.getGameTime() % delay == 0) {
            output = exchange();
            heat = (int) Math.min((long) heat + output, Integer.MAX_VALUE);
        }
        setActive(output > 0);
        MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, cold);
    }

    private int exchange() {
        HeatExchangeRecipe recipe = HeatExchangeRecipe.find(level, hot.getFluid());
        if (recipe == null) {
            return 0;
        }
        FluidStack result = recipe.result();
        if (!cold.isEmpty() && !FluidStack.isSameFluidSameComponents(cold.getFluid(), result)) {
            return 0;
        }
        int operations = Math.min(cycles, Math.min(
            hot.getFluidAmount() / recipe.fluid().amount(),
            cold.getSpace() / result.getAmount()
        ));
        if (operations <= 0) {
            return 0;
        }
        hot.drain(operations * recipe.fluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        cold.fill(result.copyWithAmount(operations * result.getAmount()), IFluidHandler.FluidAction.EXECUTE);
        return (int) (operations * recipe.heat());
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected int menuValues() {
        return VALUES;
    }

    @Override
    protected int menuValue(int index) {
        return switch (index) {
            case VALUE_HOT -> BuiltInRegistries.FLUID.getId(hot.getFluid().getFluid());
            case VALUE_HOT + 1 -> hot.getFluidAmount();
            case VALUE_COLD -> BuiltInRegistries.FLUID.getId(cold.getFluid().getFluid());
            case VALUE_COLD + 1 -> cold.getFluidAmount();
            case VALUE_CYCLES -> cycles;
            case VALUE_DELAY -> delay;
            default -> 0;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterHeatex");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new HeatExchangerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("cycles", cycles);
        tag.putInt("delay", delay);
        tag.put("hot", hot.save(registries, new CompoundTag()));
        tag.put("cold", cold.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        cycles = Math.clamp(tag.getInt("cycles"), 1, MAX_SETTING);
        delay = Math.clamp(tag.getInt("delay"), 1, MAX_SETTING);
        hot.load(registries, tag.getCompound("hot"));
        cold.load(registries, tag.getCompound("cold"));
    }
}
