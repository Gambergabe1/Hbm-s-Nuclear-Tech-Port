package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.menu.BoilerMenu;
import com.hbm.recipe.BoilingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** Heats at full strength while it is at least half charged. */
public final class ElectricBoilerBlockEntity extends AbstractBoilerBlockEntity {
    public static final int TANK_CAPACITY = 16_000;
    public static final int MAX_HEAT = 80_000;
    public static final int MAX_POWER = 50_000;
    private static final int HEAT_PER_TICK = 150;
    private static final int COOLING_WITHOUT_POWER = 100;
    private static final int IDLE_CONSUMPTION = 150;

    public ElectricBoilerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_BOILER_ELECTRIC.get(), pos, blockState, SLOT_COUNT, MAX_POWER, TANK_CAPACITY, MAX_HEAT, 30, 35);
    }

    @Override
    protected int burn(@Nullable BoilingRecipe recipe) {
        chargeFromBatterySlot(SLOT_HEATING);
        int power = energyStorage.getEnergyStored();
        if (power <= 0) {
            return -COOLING_WITHOUT_POWER;
        }
        energyStorage.consumeEnergy(Math.min(power, recipe == null ? IDLE_CONSUMPTION : recipe.power()));
        return Math.min(2 * HEAT_PER_TICK * power / MAX_POWER, HEAT_PER_TICK);
    }

    @Override
    protected boolean isHeating() {
        return energyStorage.getEnergyStored() > 0;
    }

    @Override
    protected boolean canHeatWith(ItemStack stack) {
        return HbmEnergyHelper.canDischargeIntoMachine(stack);
    }

    @Override
    protected BoilerMenu.Kind menuKind() {
        return BoilerMenu.Kind.ELECTRIC;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineElectricBoiler");
    }
}
