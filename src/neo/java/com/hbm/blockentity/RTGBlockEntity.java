package com.hbm.blockentity;

import com.hbm.item.RTGPelletItem;
import com.hbm.machine.MachinePort;
import com.hbm.menu.RTGMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Makes power from the heat of up to 15 pellets. */
public final class RTGBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_COUNT = 15;
    public static final int MAX_HEAT = 6_000;
    public static final int POWER_PER_HEAT = 25;
    private static final int MAX_POWER = 1_000_000;

    private int heat;

    public RTGBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_RTG_GREY.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        energyStorage.setTransferRates(0, MAX_POWER);
    }

    @Override
    public void serverTick() {
        heat = Math.min(RTGPelletItem.tickAll(items), MAX_HEAT);
        if (heat > 0) {
            setChanged();
        }
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() + heat * POWER_PER_HEAT);
        setActive(heat > 0);
        MachinePort.pushEnergy(level, worldPosition, Direction.NORTH, MachinePort.ALL_SIDES, energyStorage);
    }

    @Override
    protected int option() {
        return heat;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    /** Only spent pellets may be taken out. */
    @Override
    protected boolean canExtract(int slot) {
        return !(items.get(slot).getItem() instanceof RTGPelletItem);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof RTGPelletItem;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rtg");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RTGMenu(containerId, inventory, this, menuData);
    }
}
