package com.hbm.blockentity.darkfusion;

import com.hbm.api.energy.HbmLongEnergyStorage;
import com.hbm.darkfusion.StabilizerLens;
import com.hbm.menu.LongData;
import com.hbm.menu.darkfusion.DarkFusionStabilizerMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Strengthens the field around the core in front of it. Stabilizers also work through each other. */
public final class DarkFusionStabilizerBlockEntity extends AbstractCoreComponentBlockEntity {
    public static final int SLOT_LENS = 0;
    public static final long MAX_POWER = 10_000_000_000_000L;
    /** The energy grows with this power of the setting. */
    private static final int DEMAND_EXPONENT = 6;

    private final HbmLongEnergyStorage power = new HbmLongEnergyStorage(MAX_POWER, MAX_POWER, 0L).setChangeListener(this::setChanged);
    private final IEnergyStorage powerInput = power.createView(() -> true, () -> false);
    private int watts = 1;

    public DarkFusionStabilizerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.DFC_STABILIZER.get(), pos, blockState, 1, 0);
    }

    /** What cables see; the usual storage is too small. */
    public IEnergyStorage getPowerInput() {
        return powerInput;
    }

    @Override
    protected int option() {
        return watts;
    }

    public void setWatts(int watts) {
        this.watts = Mth.clamp(watts, 1, MAX_WATTS);
        setChanged();
    }

    @Override
    public void serverTick() {
        ItemStack stack = items.get(SLOT_LENS);
        StabilizerLens lens = StabilizerLens.of(stack);
        long demand = lens == null ? 0L : (long) (Math.pow(watts, DEMAND_EXPONENT) * lens.drain());
        int distance = lens == null || power.getEnergyStored() < demand ? 0 : stabilize((int) (watts * lens.field()));
        if (distance > 0) {
            power.setEnergyStored(power.getEnergyStored() - demand);
            lens.wearDown(stack, watts);
            setChanged();
        }
        setActive(distance > 0);
        setBeam(distance);
    }

    /** Returns how far away the core is, or zero if there is none. */
    private int stabilize(int strength) {
        for (int distance = 1; distance <= CORE_RANGE; distance++) {
            BlockPos pos = worldPosition.relative(facing(), distance);
            if (!level.isLoaded(pos)) {
                return 0;
            }
            BlockEntity target = level.getBlockEntity(pos);
            if (target instanceof DarkFusionCoreBlockEntity core) {
                core.strengthenField(strength);
                return distance;
            }
            if (!(target instanceof DarkFusionStabilizerBlockEntity) && !level.getBlockState(pos).isAir()) {
                return 0;
            }
        }
        return 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return StabilizerLens.of(stack) != null;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dfcStabilizer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DarkFusionStabilizerMenu(containerId, inventory, this, menuData, LongData.sending(power::getEnergyStored));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("watts", watts);
        tag.putLong("stabilizer_power", power.getEnergyStored());
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        watts = Mth.clamp(tag.getInt("watts"), 1, MAX_WATTS);
        power.setEnergyStored(tag.getLong("stabilizer_power"));
    }
}
