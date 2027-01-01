package com.hbm.blockentity.heater;

import java.util.List;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.menu.heater.OilburnerMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Burns whatever a gas flare burns. */
public final class OilburnerBlockEntity extends AbstractHeaterBlockEntity {
    public static final int SLOT_DRAIN = 0;
    public static final int SLOT_DRAINED = 1;
    public static final int SLOT_COUNT = 2;
    public static final int VALUE_FLUID = FIRST_OWN_VALUE;
    public static final int VALUE_SETTING = FIRST_OWN_VALUE + 2;
    public static final int VALUE_ON = FIRST_OWN_VALUE + 3;
    public static final int VALUES = FIRST_OWN_VALUE + 4;
    public static final int MAX_HEAT = 1_000_000;
    public static final int TANK_CAPACITY = 16_000;
    private static final int MAX_SETTING = 100;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY, fluid -> HbmDataMaps.flareFuel(fluid) > 0)
        .setRemainder(MAX_SETTING).setChangeListener(this::setChanged);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(tank), List.of());
    /** How much it burns, in mB per tick. */
    private int setting = 1;
    private boolean on;

    public OilburnerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEATER_OILBURNER.get(), pos, blockState, SLOT_COUNT);
    }

    public void turn(int change) {
        setting = Math.floorMod(setting - 1 + change, MAX_SETTING) + 1;
        setChanged();
        syncToClients();
    }

    public void toggle() {
        on = !on;
        setChanged();
    }

    @Override
    protected void serverTick() {
        emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank);
        int energy = HbmDataMaps.flareFuel(tank.getFluid());
        boolean burning = on && energy > 0 && heat < MAX_HEAT;
        output = burning ? energy * tank.drain(setting, IFluidHandler.FluidAction.EXECUTE).getAmount() : 0;
        if (burning) {
            heat = (int) Math.min((long) heat + output, Integer.MAX_VALUE);
        } else if (heat < MAX_HEAT) {
            coolDown();
        }
        setActive(burning);
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_DRAIN && FluidUtil.getFluidContained(stack).isPresent();
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_DRAINED;
    }

    @Override
    protected int menuValues() {
        return VALUES;
    }

    @Override
    protected int menuValue(int index) {
        return switch (index) {
            case VALUE_FLUID -> BuiltInRegistries.FLUID.getId(tank.getFluid().getFluid());
            case VALUE_FLUID + 1 -> tank.getFluidAmount();
            case VALUE_SETTING -> setting;
            case VALUE_ON -> on ? 1 : 0;
            default -> 0;
        };
    }

    @Override
    protected void addLookInfo(List<Component> lines) {
        lines.add(incoming(setting + " mB/t"));
        super.addLookInfo(lines);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterOilburner");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new OilburnerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag) {
        tag.putInt("setting", setting);
    }

    @Override
    protected void saveHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("setting", setting);
        tag.putBoolean("on", on);
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        setting = Math.clamp(tag.getInt("setting"), 1, MAX_SETTING);
        on = tag.getBoolean("on");
        tank.load(registries, tag.getCompound("tank"));
    }
}
