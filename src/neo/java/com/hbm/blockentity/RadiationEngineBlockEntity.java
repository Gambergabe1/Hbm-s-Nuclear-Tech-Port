package com.hbm.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.RadiationEngineMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;
import com.hbm.api.energy.HbmEnergyHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Takes the radiation out of anything. It runs better the more fuel it has. */
public final class RadiationEngineBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    /** For what the input was in. */
    public static final int SLOT_REMAINDER = 2;
    public static final int SLOT_COUNT = 3;
    public static final int MAX_FUEL = 1_000;
    public static final int MAX_STRENGTH = 10_000;
    private static final int MAX_POWER = 1_000_000;
    private static final int STRENGTH_STEPS = 32;
    private static final List<MachinePort> PORTS = List.of(new MachinePort(4, 0, 0, Direction.EAST));

    private int strength;
    private int shownStrength;

    public RadiationEngineBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_RADGEN.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        energyStorage.setTransferRates(0, Integer.MAX_VALUE);
        maxProgress = MAX_FUEL;
    }

    public static int fuelValue(ItemStack stack) {
        return (int) Math.sqrt(HbmDataMaps.radiation(stack));
    }

    /** From 0 to 1, as the renderer needs it. */
    public float getShownStrength() {
        return (float) shownStrength / STRENGTH_STEPS;
    }

    @Override
    protected int option() {
        return strength;
    }

    /** The progress is the fuel. */
    @Override
    public void serverTick() {
        ItemStack input = items.get(SLOT_INPUT);
        int fuel = fuelValue(input);
        if (fuel > 0 && progress + fuel <= MAX_FUEL) {
            ItemStack remainder = input.getCraftingRemainingItem();
            if (remainder.isEmpty() || canMergeResultIntoSlot(SLOT_REMAINDER, remainder)) {
                mergeResultIntoSlot(SLOT_REMAINDER, remainder);
                input.shrink(1);
                progress += fuel;
            }
        }
        boolean wasRunning = strength > 0;
        if (progress > 0) {
            progress--;
            strength = MAX_STRENGTH * progress / MAX_FUEL;
        } else {
            strength -= Math.min(strength, Math.max(1, strength / 10));
        }
        if (strength > 0 || wasRunning) {
            energyStorage.setEnergyStored(Math.min(energyStorage.getEnergyStored() + strength, MAX_POWER));
            setChanged();
        }
        setActive(strength > 0);
        int shown = Math.ceilDiv(strength * STRENGTH_STEPS, MAX_STRENGTH);
        if (shown != shownStrength) {
            shownStrength = shown;
            syncToClients();
        }
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, energyStorage);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_REMAINDER;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_REMAINDER;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_INPUT -> fuelValue(stack) > 0;
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.radGen");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RadiationEngineMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("shown_strength", shownStrength);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("strength", strength);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        strength = tag.getInt("strength");
        shownStrength = tag.getInt("shown_strength");
    }
}
