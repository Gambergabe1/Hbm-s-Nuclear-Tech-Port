package com.hbm.blockentity;

import com.hbm.api.energy.HbmLongEnergyStorage;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/** Uses up all the steam it gets, however much that is. Pulling the lever changes the kind of steam it takes. */
public final class LeviathanTurbineBlockEntity extends AbstractTankMachineBlockEntity {
    private static final int TANK_CAPACITY = 2_000_000_000;
    private static final long MAX_POWER = 100_000_000_000L;
    /** How long the blades keep turning after the last steam, in ticks. */
    private static final int RUN_OUT = 25;
    private static final List<HbmFluids.FluidEntry> STEAMS = List.of(HbmFluids.STEAM, HbmFluids.HOTSTEAM, HbmFluids.SUPERHOTSTEAM, HbmFluids.ULTRAHOTSTEAM);
    private static final List<MachinePort> POWER_PORTS = List.of(new MachinePort(0, 0, 11, Direction.SOUTH));
    private static final List<MachinePort> FLUID_PORTS = List.of(
        new MachinePort(3, 0, 0, Direction.EAST),
        new MachinePort(-3, 0, 0, Direction.WEST)
    );

    private final HbmFluidTank input = new HbmFluidTank(TANK_CAPACITY, fluid -> fluid.is(selectedSteam().source().get())).setChangeListener(this::onTankChanged);
    private final HbmFluidTank output = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::onTankChanged);
    private final HbmLongEnergyStorage energyStorage = new HbmLongEnergyStorage(MAX_POWER, 0L, MAX_POWER).setChangeListener(this::onTankChanged);
    private final IEnergyStorage energyView = energyStorage.createView(() -> false, () -> true);
    private int selected;
    private int turnTime;
    /** What it makes per tick at the moment. */
    private long production;

    public LeviathanTurbineBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CHUNGUS.get(), pos, blockState);
        inputs.add(input);
        outputs.add(output);
    }

    /** Which of the four kinds of steam the lever is set to. */
    public int getSelected() {
        return selected;
    }

    private HbmFluids.FluidEntry selectedSteam() {
        return STEAMS.get(selected);
    }

    /** What is in the tank becomes the next kind of steam, which is ten times as dense; ultra hot steam expands to plain steam. */
    public void pullLever() {
        selected = (selected + 1) % STEAMS.size();
        long amount = selected == 0 ? input.getFluidAmount() * 1_000L : input.getFluidAmount() / 10;
        input.setFluid(new FluidStack(selectedSteam().source().get(), (int) Math.min(amount, TANK_CAPACITY)));
        output.setFluid(FluidStack.EMPTY);
        onTankChanged();
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energyView;
    }

    @Override
    protected void serverTick() {
        FluidEnergyRecipe recipe = FluidEnergyRecipe.Kind.TURBINE.find(level, input.getFluid());
        int runs = 0;
        if (recipe != null) {
            recipe.flush(output);
            runs = recipe.run(input, output, Integer.MAX_VALUE);
        }
        long made = runs == 0 ? 0L : (long) ((double) runs * recipe.energy());
        if (made != production) {
            production = made;
            onTankChanged();
        }
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() + made);
        turnTime = runs > 0 ? RUN_OUT : Math.max(turnTime - 1, 0);
        setActive(turnTime > 0);
        MachinePort.pushEnergy(level, worldPosition, facing(), POWER_PORTS, energyView);
        MachinePort.pushFluid(level, worldPosition, facing(), FLUID_PORTS, output);
    }

    /** The blades blow steam to the back. */
    @Override
    public void clientTick() {
        if (!isActive()) {
            return;
        }
        Vec3i front = AbstractMultiblockMachineBlock.rotate(new Vec3i(0, 0, -1), facing());
        for (int i = 0; i < 10; i++) {
            double forward = level.random.nextDouble() + 1.25D;
            double side = level.random.nextGaussian() * 0.65D;
            level.addParticle(
                ParticleTypes.CLOUD,
                worldPosition.getX() + 0.5D + front.getX() * forward + front.getZ() * side,
                worldPosition.getY() + 2.5D + level.random.nextGaussian() * 0.65D,
                worldPosition.getZ() + 0.5D + front.getZ() * forward + front.getX() * side,
                front.getX() * -0.2D, 0.0D, front.getZ() * -0.2D
            );
        }
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(String.format("%,d / %,d HE", energyStorage.getEnergyStored(), MAX_POWER)));
        lines.add(Component.literal(String.format("%,d HE/t", production)));
        lines.add(Component.translatable("hbm.leviathan.selected", new FluidStack(selectedSteam().source().get(), 1).getHoverName()));
        lines.addAll(super.getLookInfo());
        return lines;
    }

    @Override
    protected void saveMachineData(CompoundTag tag) {
        tag.putLong("power", energyStorage.getEnergyStored());
        tag.putLong("production", production);
        tag.putInt("selected", selected);
    }

    @Override
    protected void loadMachineData(CompoundTag tag) {
        energyStorage.setEnergyStored(tag.getLong("power"));
        production = tag.getLong("production");
        selected = Math.floorMod(tag.getInt("selected"), STEAMS.size());
    }
}
