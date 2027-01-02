package com.hbm.blockentity;

import java.util.ArrayList;
import java.util.List;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Runs {@link FluidEnergyRecipe.Kind#HEAT_BOILING} recipes with the heat that mirrors send. What it does not use up
 * lets everything that lives nearby catch fire.
 */
public final class SolarBoilerBlockEntity extends AbstractTankMachineBlockEntity {
    private static final int INPUT_CAPACITY = 10_000_000;
    private static final int OUTPUT_CAPACITY = 1_000_000_000;
    /** Enough to boil 320 buckets of water. */
    private static final int MAX_HEAT = 32_000_000;
    private static final double HEAT_KEPT = 0.999D;
    private static final double MAX_BURN_RADIUS = 64.0D;
    private static final int BURN_INTERVAL = 10;
    private static final float BURN_SECONDS = 5.0F;
    private static final List<MachinePort> PORTS = List.of(new MachinePort(0, 3, 0, Direction.UP), new MachinePort(0, -1, 0, Direction.DOWN));

    private final HbmFluidTank input = new HbmFluidTank(INPUT_CAPACITY, fluid -> FluidEnergyRecipe.Kind.HEAT_BOILING.find(level, fluid) != null)
        .setChangeListener(this::onTankChanged);
    private final HbmFluidTank output = new HbmFluidTank(OUTPUT_CAPACITY).setChangeListener(this::onTankChanged);
    private int heat;
    private int heatInput;
    /** What mirrors have sent since the last tick. */
    private int pendingHeat;

    public SolarBoilerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_SOLAR_BOILER.get(), pos, blockState);
        inputs.add(input);
        outputs.add(output);
    }

    public void addSunlight(int heat) {
        pendingHeat += heat;
    }

    @Override
    protected void serverTick() {
        int previousHeat = heat;
        int previousInput = heatInput;
        FluidEnergyRecipe recipe = FluidEnergyRecipe.Kind.HEAT_BOILING.find(level, input.getFluid());
        if (recipe != null) {
            recipe.flush(output);
            heat -= (int) (recipe.run(input, output, (int) (heat / recipe.energy())) * recipe.energy());
        }
        heatInput = pendingHeat;
        pendingHeat = 0;
        heat = Math.min(MAX_HEAT, (int) ((heat + heatInput) * HEAT_KEPT));
        if (heat != previousHeat || heatInput != previousInput) {
            onTankChanged();
        }
        MachinePort.pushFluid(level, worldPosition, facing(), PORTS, output);
        if (level.getGameTime() % BURN_INTERVAL == 0) {
            burn();
        }
    }

    private void burn() {
        double radius = MAX_BURN_RADIUS * Math.sqrt(heat / (double) MAX_HEAT);
        if (radius > 1.0D) {
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.above()).inflate(radius))) {
                entity.igniteForSeconds(BURN_SECONDS);
            }
        }
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(String.format("%,d TU", heat)));
        lines.add(Component.empty().append(Component.literal("-> ").withStyle(ChatFormatting.GREEN)).append(String.format("%,d TU/t", heatInput)));
        lines.addAll(super.getLookInfo());
        return lines;
    }

    @Override
    protected void saveMachineData(CompoundTag tag) {
        tag.putInt("heat", heat);
        tag.putInt("heatInput", heatInput);
    }

    @Override
    protected void loadMachineData(CompoundTag tag) {
        heat = tag.getInt("heat");
        heatInput = tag.getInt("heatInput");
    }
}
