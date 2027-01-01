package com.hbm.blockentity.rbmk;

import com.hbm.menu.rbmk.RBMKConsoleMenu;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.BitSet;
import java.util.function.Predicate;

/**
 * Shows and controls the 15x15 columns around the column it was linked to.
 * Ported from the 1.12.2 TileEntityRBMKConsole. The same class holds the last received data on the client.
 */
public class RBMKConsoleBlockEntity extends BlockEntity implements MenuProvider {
    public static final int WIDTH = 15;
    public static final int COLUMNS = WIDTH * WIDTH;
    public static final int SCREENS = 6;
    /** Display slot of the graph; the slots before it are the screens. */
    public static final int GRAPH = SCREENS;
    public static final int HISTORY = 40;
    private static final int UPDATE_INTERVAL = 10;

    public enum Reading {
        NONE(0),
        COL_TEMP(18),
        FUEL_TEMP(90),
        ROD_EXTRACTION(36),
        FLUX(108),
        FUEL_DEPLETION(54),
        FUEL_POISON(72);

        private final int textureX;

        Reading(int textureX) {
            this.textureX = textureX;
        }

        public int textureX() {
            return textureX;
        }

        /** The value this reading takes from a column, or NaN if the column has none. */
        private double read(CompoundTag column) {
            return switch (this) {
                case NONE -> Double.NaN;
                case COL_TEMP -> column.getDouble("heat");
                case FUEL_TEMP -> column.contains("c_heat") ? column.getDouble("c_heat") : Double.NaN;
                case ROD_EXTRACTION -> column.contains("level") ? column.getDouble("level") * 100.0D : Double.NaN;
                case FLUX -> column.contains("flux") ? column.getDouble("flux") : Double.NaN;
                case FUEL_DEPLETION -> column.contains("enrichment") ? 100.0D - column.getDouble("enrichment") * 100.0D : Double.NaN;
                case FUEL_POISON -> column.contains("xenon") ? column.getDouble("xenon") : Double.NaN;
            };
        }

        private static Reading byIndex(int index) {
            return values()[Math.floorMod(index, values().length)];
        }
    }

    private static final class Display {
        private Reading reading = Reading.NONE;
        private BitSet columns = new BitSet(COLUMNS);
        private double value;

        private void update(CompoundTag[] data) {
            double sum = 0.0D;
            int count = 0;
            for (int i = columns.nextSetBit(0); i >= 0 && i < COLUMNS; i = columns.nextSetBit(i + 1)) {
                double read = data[i] == null ? Double.NaN : reading.read(data[i]);
                if (!Double.isNaN(read)) {
                    sum += read;
                    count++;
                }
            }
            value = count == 0 ? 0.0D : sum / count;
        }
    }

    @Nullable
    private BlockPos target;
    private final CompoundTag[] columns = new CompoundTag[COLUMNS];
    private final Display[] displays = new Display[SCREENS + 1];
    private int[] history = new int[HISTORY];

    public RBMKConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_CONSOLE_BE.get(), pos, state);
        for (int i = 0; i < displays.length; i++) {
            displays[i] = new Display();
        }
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % UPDATE_INTERVAL != 0L) {
            return;
        }
        scan();
        for (Display display : displays) {
            display.update(columns);
        }
        System.arraycopy(history, 1, history, 0, HISTORY - 1);
        history[HISTORY - 1] = (int) displays[GRAPH].value;

        for (ServerPlayer player : serverLevel.players()) {
            if (player.containerMenu instanceof RBMKConsoleMenu menu && menu.controls(this)) {
                player.connection.send(ClientboundBlockEntityDataPacket.create(this, (console, registries) -> writeView()));
            }
        }
    }

    private void scan() {
        for (int i = 0; i < COLUMNS; i++) {
            AbstractRBMKBlockEntity column = columnAt(i);
            if (column == null) {
                columns[i] = null;
                continue;
            }
            CompoundTag tag = new CompoundTag();
            tag.putInt("type", column.columnType().ordinal());
            tag.putDouble("heat", column.getHeat());
            tag.putDouble("max_heat", column.maxHeat());
            tag.putBoolean("moderated", column.isModerated());
            column.writeConsoleData(tag);
            columns[i] = tag;
        }
    }

    @Nullable
    private AbstractRBMKBlockEntity columnAt(int index) {
        if (target == null || level == null) {
            return null;
        }
        BlockPos pos = target.offset(index % WIDTH - WIDTH / 2, 0, index / WIDTH - WIDTH / 2);
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AbstractRBMKBlockEntity column ? column : null;
    }

    /** Links the console and assigns the screens to what the reactor has. */
    public void link(BlockPos target) {
        this.target = target.immutable();
        scan();
        BitSet fuel = select(type -> type == RBMKColumnType.FUEL);
        BitSet control = select(type -> type == RBMKColumnType.CONTROL);
        assign(0, Reading.COL_TEMP, fuel);
        assign(1, Reading.FUEL_TEMP, fuel);
        assign(2, Reading.ROD_EXTRACTION, control);
        assign(3, Reading.FLUX, fuel);
        assign(4, Reading.FUEL_DEPLETION, fuel);
        assign(5, Reading.FUEL_POISON, fuel);
        assign(GRAPH, Reading.FLUX, fuel);
        history = new int[HISTORY];
        setChanged();
    }

    private void assign(int slot, Reading reading, BitSet selection) {
        displays[slot].reading = reading;
        displays[slot].columns = (BitSet) selection.clone();
    }

    public BitSet select(Predicate<RBMKColumnType> filter) {
        BitSet selection = new BitSet(COLUMNS);
        for (int i = 0; i < COLUMNS; i++) {
            if (columns[i] != null && filter.test(columnType(i))) {
                selection.set(i);
            }
        }
        return selection;
    }

    public void setControlRods(BitSet selection, double extraction) {
        for (int i = selection.nextSetBit(0); i >= 0 && i < COLUMNS; i = selection.nextSetBit(i + 1)) {
            if (columnAt(i) instanceof RBMKControlRodBlockEntity rod) {
                rod.setTarget(extraction);
            }
        }
    }

    public void setAllControlRods(double extraction) {
        BitSet all = new BitSet(COLUMNS);
        all.set(0, COLUMNS);
        setControlRods(all, extraction);
    }

    public void cycleReading(int slot) {
        if (slot < 0 || slot >= displays.length) {
            return;
        }
        displays[slot].reading = Reading.byIndex(displays[slot].reading.ordinal() + 1);
        if (slot == GRAPH) {
            history = new int[HISTORY];
        }
        setChanged();
    }

    public void assignColumns(int slot, BitSet selection) {
        if (slot >= 0 && slot < displays.length) {
            displays[slot].columns = (BitSet) selection.clone();
            setChanged();
        }
    }

    @Nullable
    public CompoundTag column(int index) {
        return index >= 0 && index < COLUMNS ? columns[index] : null;
    }

    public RBMKColumnType columnType(int index) {
        RBMKColumnType[] types = RBMKColumnType.values();
        return types[Mth.clamp(columns[index].getInt("type"), 0, types.length - 1)];
    }

    public Reading reading(int slot) {
        return displays[slot].reading;
    }

    public double value(int slot) {
        return displays[slot].value;
    }

    public int[] history() {
        return history;
    }

    private CompoundTag writeView() {
        CompoundTag tag = new CompoundTag();
        CompoundTag columnTag = new CompoundTag();
        for (int i = 0; i < COLUMNS; i++) {
            if (columns[i] != null) {
                columnTag.put(Integer.toString(i), columns[i]);
            }
        }
        tag.put("columns", columnTag);
        for (int i = 0; i < displays.length; i++) {
            tag.putInt("reading" + i, displays[i].reading.ordinal());
            tag.putDouble("value" + i, displays[i].value);
        }
        tag.putIntArray("history", history);
        return tag;
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        CompoundTag tag = packet.getTag();
        CompoundTag columnTag = tag.getCompound("columns");
        for (int i = 0; i < COLUMNS; i++) {
            String key = Integer.toString(i);
            columns[i] = columnTag.contains(key) ? columnTag.getCompound(key) : null;
        }
        for (int i = 0; i < displays.length; i++) {
            displays[i].reading = Reading.byIndex(tag.getInt("reading" + i));
            displays[i].value = tag.getDouble("value" + i);
        }
        int[] received = tag.getIntArray("history");
        history = received.length == HISTORY ? received : new int[HISTORY];
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        target = NbtUtils.readBlockPos(tag, "target").orElse(null);
        for (int i = 0; i < displays.length; i++) {
            displays[i].reading = Reading.byIndex(tag.getInt("reading" + i));
            displays[i].columns = BitSet.valueOf(tag.getLongArray("assigned" + i));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (target != null) {
            tag.put("target", NbtUtils.writeBlockPos(target));
        }
        for (int i = 0; i < displays.length; i++) {
            tag.putInt("reading" + i, displays[i].reading.ordinal());
            tag.putLongArray("assigned" + i, displays[i].columns.toLongArray());
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RBMKConsoleMenu(containerId, inventory, worldPosition);
    }
}
