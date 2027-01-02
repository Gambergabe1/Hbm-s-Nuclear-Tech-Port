package com.hbm.blockentity;

import com.hbm.menu.RadarMenu;
import com.hbm.radar.Radar;
import com.hbm.radar.RadarContact;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Finds missiles and players high above it and gives a redstone signal. */
public final class RadarBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int RANGE = 2_000;
    /** Radars that are lower than this do not work. */
    public static final int MIN_ALTITUDE = 55;
    /** It misses what is less than this above it. */
    private static final int BLIND_HEIGHT = 30;
    private static final int MAX_POWER = 100_000;
    private static final int POWER_PER_TICK = 500;
    private static final int SCAN_INTERVAL = 5;
    private static final int PING_INTERVAL = 40;
    private static final int MAX_SIGNAL = 15;

    /** What one can switch on and off. */
    public enum Mode {
        MISSILES,
        PLAYERS,
        /** Only missiles that come down nearby cause a signal. */
        SMART,
        /** The signal tells the distance instead of the kind. */
        DISTANCE;

        public boolean isOn(int modes) {
            return (modes & 1 << ordinal()) != 0;
        }
    }

    private static final int JAMMED = 1 << Mode.values().length;
    private static final int DEFAULT_MODES = 1 << Mode.MISSILES.ordinal() | 1 << Mode.SMART.ordinal() | 1 << Mode.DISTANCE.ordinal();

    private int modes = DEFAULT_MODES;
    private boolean jammed;
    private int signal;
    private List<Radar.Blip> blips = List.of();

    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_RADAR.get(), pos, state, 0, MAX_POWER);
    }

    public static boolean isJammed(int option) {
        return (option & JAMMED) != 0;
    }

    public List<Radar.Blip> blips() {
        return blips;
    }

    public int signal() {
        return signal;
    }

    public void toggle(Mode mode) {
        modes ^= 1 << mode.ordinal();
        setChanged();
    }

    @Override
    protected int option() {
        return modes | (jammed ? JAMMED : 0);
    }

    @Override
    public void serverTick() {
        boolean running = worldPosition.getY() >= MIN_ALTITUDE && energyStorage.getEnergyStored() > 0;
        long time = level.getGameTime() + worldPosition.hashCode();
        if (running) {
            energyStorage.setEnergyStored(Math.max(0, energyStorage.getEnergyStored() - POWER_PER_TICK));
            if (Math.floorMod(time, PING_INTERVAL) == 0 && !level.getBlockState(worldPosition.below()).is(HbmBlocks.MUFFLER.get())) {
                level.playSound(null, worldPosition, HbmSoundEvents.BLOCK_SONAR_PING, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        setActive(running);
        if (!running) {
            jammed = false;
            blips = List.of();
            setSignal(0);
        } else if (Math.floorMod(time, SCAN_INTERVAL) == 0) {
            scan();
        }
    }

    private void scan() {
        Vec3 center = Vec3.atCenterOf(worldPosition);
        List<Entity> found = Radar.scan(level, center, RANGE, worldPosition.getY() + BLIND_HEIGHT);
        jammed = found.stream().anyMatch(Radar::jams);
        List<Radar.Blip> seen = new ArrayList<>();
        int strongest = 0;
        if (!jammed) {
            for (Entity entity : found) {
                RadarContact contact = RadarContact.of(entity);
                if (!(contact == RadarContact.PLAYER ? Mode.PLAYERS : Mode.MISSILES).isOn(modes)) {
                    continue;
                }
                seen.add(Radar.Blip.of(contact, entity));
                if (contact == RadarContact.PLAYER || !Mode.SMART.isOn(modes) || Radar.isComingDown(entity, center)) {
                    strongest = Math.max(strongest, signalFor(contact, entity, center));
                }
            }
        }
        blips = seen;
        setSignal(strongest);
    }

    private int signalFor(RadarContact contact, Entity entity, Vec3 center) {
        if (!Mode.DISTANCE.isOn(modes)) {
            return Math.min(MAX_SIGNAL, contact.ordinal() + 1);
        }
        double distance = Math.hypot(entity.getX() - center.x, entity.getZ() - center.z);
        return Math.max(1, MAX_SIGNAL - (int) (distance / (RANGE * Math.sqrt(2.0D)) * MAX_SIGNAL));
    }

    private void setSignal(int signal) {
        if (this.signal != signal) {
            this.signal = signal;
            setChanged();
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            for (Direction side : Direction.values()) {
                level.updateNeighborsAt(worldPosition.relative(side), getBlockState().getBlock());
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return false;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.radar");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RadarMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("modes", modes);
        tag.putInt("signal", signal);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        modes = tag.contains("modes") ? tag.getInt("modes") : DEFAULT_MODES;
        signal = tag.getInt("signal");
    }
}
