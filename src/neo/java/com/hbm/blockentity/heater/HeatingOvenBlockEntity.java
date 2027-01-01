package com.hbm.blockentity.heater;

import com.hbm.menu.heater.FireboxMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public final class HeatingOvenBlockEntity extends FireboxBlockEntity {
    private static final int MAX_HEAT = 500_000;
    private static final int BASE_OUTPUT = 500;
    private static final double TIME_FACTOR = 0.125D;
    private static final double PULL_EFFICIENCY = 0.5D;

    public HeatingOvenBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEATER_OVEN.get(), pos, blockState);
    }

    @Override
    protected int maxHeat() {
        return MAX_HEAT;
    }

    @Override
    protected int baseOutput() {
        return BASE_OUTPUT;
    }

    @Override
    protected double timeFactor() {
        return TIME_FACTOR;
    }

    @Override
    protected void serverTick() {
        pullHeat(PULL_EFFICIENCY, MAX_HEAT);
        super.serverTick();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterOven");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return FireboxMenu.oven(containerId, inventory, this, menuData);
    }
}
