package com.hbm.blockentity.heater;

import com.hbm.item.RTGPelletItem;
import com.hbm.menu.heater.RadioThermalHeaterMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class RadioThermalHeaterBlockEntity extends AbstractHeaterBlockEntity {
    public static final int SLOT_COUNT = 15;
    public static final int MAX_HEAT = 750_000;
    private static final int OUTPUT_FACTOR = 10;
    private static final double PULL_EFFICIENCY = 0.85D;

    public RadioThermalHeaterBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEATER_RT.get(), pos, blockState, SLOT_COUNT);
    }

    @Override
    protected void serverTick() {
        heat = (int) (heat * 0.999D);
        pullHeat(PULL_EFFICIENCY, Integer.MAX_VALUE);
        output = RTGPelletItem.tickAll(items) * OUTPUT_FACTOR;
        heat = Math.min(heat + output, MAX_HEAT);
        setActive(output > 0);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof RTGPelletItem;
    }

    /** Only pellets that are used up. */
    @Override
    protected boolean canExtract(int slot) {
        return !(items.get(slot).getItem() instanceof RTGPelletItem);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterRadioThermal");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RadioThermalHeaterMenu(containerId, inventory, this, menuData);
    }
}
