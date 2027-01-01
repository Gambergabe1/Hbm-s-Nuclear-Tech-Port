package com.hbm.blockentity;

import com.hbm.api.block.HeatSource;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Takes heat from the heater below, a tenth of the difference every tick, and runs {@link FluidEnergyRecipe.Kind#HEAT_BOILING} recipes with it. */
public final class HeatBoilerBlockEntity extends AbstractTankMachineBlockEntity {
    private static final int INPUT_CAPACITY = 640_000;
    private static final int OUTPUT_CAPACITY = 64_000_000;
    /** Enough to boil 128 buckets of water. */
    private static final int MAX_HEAT = 12_800_000;
    private static final double DIFFUSION = 0.1D;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(2, 0, 0, Direction.EAST),
        new MachinePort(-2, 0, 0, Direction.WEST),
        new MachinePort(0, 4, 0, Direction.UP)
    );

    private final HbmFluidTank input = new HbmFluidTank(INPUT_CAPACITY, fluid -> FluidEnergyRecipe.Kind.HEAT_BOILING.find(level, fluid) != null)
        .setRemainder(100).setChangeListener(this::onTankChanged);
    private final HbmFluidTank output = new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::onTankChanged);
    private int heat;

    public HeatBoilerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HEAT_BOILER.get(), pos, blockState);
        inputs.add(input);
        outputs.add(output);
    }

    @Override
    protected void serverTick() {
        pullHeat();
        FluidEnergyRecipe recipe = FluidEnergyRecipe.Kind.HEAT_BOILING.find(level, input.getFluid());
        if (recipe != null) {
            recipe.flush(output);
            heat -= (int) (recipe.run(input, output, (int) (heat / recipe.energy())) * recipe.energy());
        }
        MachinePort.pushFluid(level, worldPosition, facing(), PORTS, output);
    }

    private void pullHeat() {
        int previous = heat;
        HeatSource source = HeatSource.below(level, worldPosition);
        int difference = source == null ? 0 : source.getHeatStored() - heat;
        if (difference > 0) {
            int pulled = Math.min((int) Math.ceil(difference * DIFFUSION), MAX_HEAT - heat);
            source.useUpHeat(pulled);
            heat += pulled;
        } else if (source == null || difference < 0) {
            heat = Math.max(heat - Math.max(heat / 1_000, 1), 0);
        }
        if (heat != previous) {
            onTankChanged();
        }
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(String.format("%,d TU", heat)));
        lines.addAll(super.getLookInfo());
        return lines;
    }

    @Override
    protected void saveMachineData(CompoundTag tag) {
        tag.putInt("heat", heat);
    }

    @Override
    protected void loadMachineData(CompoundTag tag) {
        heat = tag.getInt("heat");
    }
}
