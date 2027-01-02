package com.hbm.blockentity.darkfusion;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.darkfusion.LaserReceiver;
import com.hbm.menu.LongData;
import com.hbm.menu.darkfusion.DarkFusionEmitterMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Turns energy into a beam of sparks, and passes on what other beams bring it. */
public final class DarkFusionEmitterBlockEntity extends AbstractCoreComponentBlockEntity implements LaserReceiver {
    public static final int MAX_POWER = 1_000_000_000;
    public static final int TANK_CAPACITY = 64_000;
    /** {@link #option} holds the power level and this. */
    public static final int FLAG_ON = 1 << 7;
    public static final int RANGE = 50;

    private static final int ENERGY_PER_WATT = MAX_POWER / 2_000;
    private static final int SPARKS_PER_WATT = 100;
    private static final float DAMAGE_PER_SPARK = 1.0E-6F;
    private static final float FIRE_SECONDS = 10.0F;
    /** Whatever is harder than this stops every beam. */
    private static final float INDESTRUCTIBLE = 10_000.0F;
    private static final double DESTRUCTION_PER_SPARK = 1.0E-8D;

    private final HbmFluidTank coolant = new HbmFluidTank(TANK_CAPACITY, fluid -> fluid.is(HbmFluids.CRYOGEL.fluidType().get())).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(coolant);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private int watts = 1;
    private boolean on;
    /** What has come in since the last tick. */
    private long received;
    private long sparks;
    private int shownMagnitude;

    public DarkFusionEmitterBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.DFC_EMITTER.get(), pos, blockState, 0, MAX_POWER);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected int option() {
        return watts | (on ? FLAG_ON : 0);
    }

    public void toggle() {
        on = !on;
        setChanged();
    }

    public void setWatts(int watts) {
        this.watts = Mth.clamp(watts, 1, MAX_WATTS);
        setChanged();
    }

    /** The power of ten of the sparks in the beam, for its width. */
    public int getMagnitude() {
        return shownMagnitude;
    }

    /** Takes beams from every side but the front. */
    @Override
    public void receiveLaser(long sparks, Direction travel) {
        if (travel.getOpposite() != facing()) {
            received += sparks;
        }
    }

    @Override
    public void serverTick() {
        long charge = received;
        received = 0L;
        if ((charge > 0L || sparks > 0L) && !coolDown(coolant)) {
            return;
        }
        int demand = ENERGY_PER_WATT * watts;
        if (on && energyStorage.getEnergyStored() >= demand) {
            energyStorage.consumeEnergy(demand);
            charge += (long) SPARKS_PER_WATT * watts;
        }
        sparks = on ? charge : 0L;
        setActive(on);
        int magnitude = (int) Math.log10(Math.max(1L, sparks));
        if (magnitude != shownMagnitude) {
            shownMagnitude = magnitude;
            syncToClients();
        }
        setBeam(sparks > 0L ? fire(sparks / MAX_WATTS * watts + sparks % MAX_WATTS * watts / MAX_WATTS) : 0);
    }

    /** Returns how far the beam gets. */
    private int fire(long strength) {
        Direction facing = facing();
        int length = 0;
        while (length < RANGE) {
            length++;
            BlockPos pos = worldPosition.relative(facing, length);
            if (!level.isLoaded(pos)) {
                break;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            BlockEntity target = level.getBlockEntity(pos);
            if (target instanceof DarkFusionCoreBlockEntity core) {
                strength = core.fuse(strength);
                continue;
            }
            if (target instanceof LaserReceiver receiver) {
                receiver.receiveLaser(strength, facing);
            } else if (state.getBlock() instanceof LiquidBlock) {
                level.removeBlock(pos, false);
            } else {
                float resistance = state.getBlock().getExplosionResistance();
                if (resistance < INDESTRUCTIBLE && level.random.nextDouble() * Math.max(resistance, 0.1F) < strength * DESTRUCTION_PER_SPARK) {
                    level.destroyBlock(pos, false);
                }
            }
            break;
        }
        AABB path = new AABB(worldPosition.relative(facing)).minmax(new AABB(worldPosition.relative(facing, length)));
        for (Entity entity : level.getEntities((Entity) null, path)) {
            entity.hurt(level.damageSources().source(HbmDamageTypes.SINGULARITY), sparks * DAMAGE_PER_SPARK);
            entity.igniteForSeconds(FIRE_SECONDS);
        }
        return length;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dfcEmitter");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DarkFusionEmitterMenu(containerId, inventory, this, menuData, LongData.sending(() -> sparks));
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveClientData(tag, registries);
        tag.putInt("magnitude", shownMagnitude);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("on", on);
        tag.putInt("watts", watts);
        tag.putLong("sparks", sparks);
        tag.put("coolant", coolant.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        shownMagnitude = tag.getInt("magnitude");
        on = tag.getBoolean("on");
        watts = Mth.clamp(tag.getInt("watts"), 1, MAX_WATTS);
        sparks = tag.getLong("sparks");
        coolant.load(registries, tag.getCompound("coolant"));
    }
}
