package com.hbm.blockentity.reactor;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.reactor.CoreHatchBlock;
import com.hbm.block.reactor.SmallReactorBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.menu.LongData;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.reactor.Meltdown;
import com.hbm.reactor.SteamGrade;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmTags;
import com.hbm.world.Visitors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A nuclear reactor: fuel heats the core, coolant carries the heat to the hull, and there water becomes steam. A core that
 * gets too hot blows up.
 */
public abstract class AbstractReactorBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int MAX_CORE_HEAT = 50_000;
    public static final int MAX_HULL_HEAT = 100_000;
    public static final int MAX_RODS = 100;
    public static final int TANKS = 3;
    public static final int TANK_WATER = 0;
    public static final int TANK_COOLANT = 1;
    public static final int TANK_STEAM = 2;
    /** The menu option holds the steam grade, and this if the reactor runs. */
    public static final int FLAG_ON = 4;
    /** What a remote control switches the reactor off for. */
    public static final int LOW_FLUID = 100;
    public static final int CRITICAL_CORE_HEAT = 47_500;

    private static final int COOLANT_PER_TICK = 10;
    private static final double HEAT_TRANSFER = 0.175D;
    private static final double CORE_KEEPS = 0.9D;
    private static final double HULL_KEEPS = 0.915D;
    private static final float RADIATION = 50.0F;
    private static final float RADIATION_LIMIT = 4.0F;

    protected final HbmFluidTank water;
    protected final HbmFluidTank coolant;
    protected final HbmFluidTank steam;
    protected int coreHeat;
    protected int hullHeat;
    /** How far the control rods are out, in percent. */
    protected int rods;
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;
    private SteamGrade grade = SteamGrade.STEAM;

    protected AbstractReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int waterCapacity, int coolantCapacity, int steamCapacity) {
        super(type, pos, blockState, slotCount, 0);
        water = new HbmFluidTank(waterCapacity, stack -> stack.is(Fluids.WATER)).setChangeListener(this::setChanged);
        coolant = new HbmFluidTank(coolantCapacity, stack -> stack.is(HbmFluids.COOLANT.fluidType().get())).setChangeListener(this::setChanged);
        steam = new HbmFluidTank(steamCapacity).setChangeListener(this::setChanged);
        tanks = List.of(water, coolant, steam);
        fluidHandler = new MachineFluidHandler(List.of(water, coolant), List.of(steam));
    }

    /** The reactor that this block belongs to or gives access to, or null. */
    @Nullable
    public static AbstractReactorBlockEntity at(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SmallReactorBlock block) {
            return block.machineAt(level, state, pos) instanceof AbstractReactorBlockEntity reactor ? reactor : null;
        }
        if (state.getBlock() instanceof CoreHatchBlock hatch) {
            return hatch.coreBehind(level, pos, state) instanceof AbstractReactorBlockEntity reactor ? reactor : null;
        }
        return level.getBlockEntity(pos) instanceof AbstractReactorBlockEntity reactor ? reactor : null;
    }

    /** Whether radiation does not get through this block. */
    public static boolean isShielding(BlockState state) {
        return state.is(HbmTags.RADIATION_SHIELDING);
    }

    public abstract boolean isOn();

    public abstract void setOn(boolean on);

    /** From 0 to 100. */
    public abstract int getFuelPercent();

    /** Moves the control rods by hand, if the reactor lets one do so. */
    public void setRods(int rods) {
    }

    public final int getCoreHeat() {
        return coreHeat;
    }

    public final int getHullHeat() {
        return hullHeat;
    }

    public final int getRods() {
        return rods;
    }

    public final SteamGrade getGrade() {
        return grade;
    }

    public final HbmFluidTank getTank(int tank) {
        return tanks.get(tank);
    }

    /** Switches to the next kind of steam and converts what is there. */
    public final void compress() {
        SteamGrade next = grade.next();
        long amount = (long) steam.getFluidAmount() * next.perWater() / grade.perWater();
        grade = next;
        steam.setFluid(grade.stack((int) Math.min(amount, steam.getCapacity())));
        setChanged();
    }

    @Override
    protected final List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public final IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected final int option() {
        return grade.ordinal() | (isOn() ? FLAG_ON : 0);
    }

    /** In the order in which {@link com.hbm.menu.AbstractReactorMenu} reads them. */
    protected LongData numbers() {
        return LongData.sending(() -> coreHeat, () -> hullHeat, () -> rods);
    }

    /** Brings heat from the core to the hull, if there is coolant. */
    protected final void cool(double factor) {
        if (coreHeat > 0 && !coolant.isEmpty() && hullHeat < MAX_HULL_HEAT) {
            hullHeat = (int) (hullHeat + coreHeat * HEAT_TRANSFER * factor);
            coreHeat = (int) (coreHeat * CORE_KEEPS);
            coolant.drain(COOLANT_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
        }
        hullHeat = Math.min(hullHeat, MAX_HULL_HEAT);
    }

    /** @param fullSteam how much steam there would be if the hull was as hot as possible */
    protected final void boil(double fullSteam) {
        if (hullHeat <= 0 || water.isEmpty()) {
            return;
        }
        double wanted = (double) hullHeat / MAX_HULL_HEAT * fullSteam;
        int needed = Mth.ceil(wanted / grade.perWater());
        int used = water.drain(needed, IFluidHandler.FluidAction.EXECUTE).getAmount();
        int made = used < needed ? used * grade.perWater() : (int) wanted;
        steam.setFluid(grade.stack(Math.min(steam.getFluidAmount() + made, steam.getCapacity())));
        hullHeat = (int) (hullHeat * HULL_KEEPS);
    }

    /** @param share of the radiation that gets out */
    protected final void radiate(float share, float limitShare) {
        if (share > 0.0F && level instanceof ServerLevel serverLevel) {
            ChunkRadiation.increase(serverLevel, worldPosition, RADIATION * share, RADIATION * RADIATION_LIMIT * limitShare);
        }
    }

    protected final boolean isOverheated() {
        return coreHeat > MAX_CORE_HEAT;
    }

    /** Nothing that was in the reactor comes out of it. */
    protected final void meltDown(ServerLevel serverLevel, float power, float radiation, float radiationLimit, Runnable debris) {
        clearContent();
        double x = worldPosition.getX() + 0.5D;
        double y = worldPosition.getY() + 0.5D;
        double z = worldPosition.getZ() + 0.5D;
        BlockPos pos = worldPosition;
        serverLevel.removeBlock(pos, false);
        serverLevel.explode(null, x, y, z, power, true, Level.ExplosionInteraction.BLOCK);
        Meltdown.contaminate(serverLevel, pos);
        Visitors.markWitnesses(serverLevel, pos);
        debris.run();
        ChunkRadiation.increase(serverLevel, pos, radiation, radiationLimit);
    }

    /** The renderer shows the rods and the glow of the core. */
    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("core_heat", coreHeat);
        tag.putInt("rods", rods);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("core_heat", coreHeat);
        tag.putInt("hull_heat", hullHeat);
        tag.putInt("rods", rods);
        tag.putInt("steam_grade", grade.ordinal());
        tag.put("water", water.save(registries, new CompoundTag()));
        tag.put("coolant", coolant.save(registries, new CompoundTag()));
        tag.put("steam", steam.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        coreHeat = tag.getInt("core_heat");
        hullHeat = tag.getInt("hull_heat");
        rods = tag.getInt("rods");
        grade = SteamGrade.byId(tag.getInt("steam_grade"));
        water.load(registries, tag.getCompound("water"));
        coolant.load(registries, tag.getCompound("coolant"));
        steam.load(registries, tag.getCompound("steam"));
    }
}
