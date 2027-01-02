package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Makes power from hot fluids next to it, such as corium, without using them up. */
public final class GeothermalGeneratorBlockEntity extends AbstractPassiveGeneratorBlockEntity {
    private static final int MAX_POWER = 500;
    private static final int UPDATE_INTERVAL = 80;
    /** Boiling water, in kelvins. Only what is hotter counts. */
    private static final int MIN_TEMPERATURE = 373;
    private static final int KELVINS_PER_POWER = 8;

    private int production;
    private int untilUpdate;

    public GeothermalGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_GEO.get(), pos, blockState, MAX_POWER);
    }

    @Override
    protected int production() {
        if (untilUpdate-- <= 0) {
            untilUpdate = UPDATE_INTERVAL;
            production = 0;
            for (Direction side : Direction.values()) {
                BlockPos pos = worldPosition.relative(side);
                production += level.isLoaded(pos) ? powerOf(pos) : 0;
            }
        }
        return production;
    }

    /** Ordinary lava does not count, as in the original. */
    private int powerOf(BlockPos pos) {
        Integer heat = level.getBlockState(pos).getBlockHolder().getData(HbmDataMaps.GEOTHERMAL_HEAT);
        if (heat != null) {
            return heat;
        }
        FluidState fluid = level.getFluidState(pos);
        return fluid.isEmpty() || fluid.getFluidType() == NeoForgeMod.LAVA_TYPE.value()
            ? 0
            : Math.max(0, fluid.getFluidType().getTemperature(fluid, level, pos) - MIN_TEMPERATURE) / KELVINS_PER_POWER;
    }
}
