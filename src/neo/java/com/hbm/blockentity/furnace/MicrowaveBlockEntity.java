package com.hbm.blockentity.furnace;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.MicrowaveMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A small furnace with a speed setting. The fastest one is too much for it. */
public final class MicrowaveBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int MAX_SPEED = 5;
    private static final int MAX_POWER = 50_000;
    private static final int POWER_PER_TICK = 50;
    private static final int DURATION = 300;
    private static final float EXPLOSION_POWER = 7.5F;

    private int speed;

    public MicrowaveBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_MICROWAVE.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = DURATION;
    }

    public int getSpeed() {
        return speed;
    }

    public void changeSpeed(int change) {
        speed = Math.clamp(speed + change, 0, MAX_SPEED);
        setChanged();
        syncToClients();
    }

    @Override
    protected int option() {
        return speed;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        ItemStack result = speed > 0 && energyStorage.getEnergyStored() >= POWER_PER_TICK ? Smelting.result(level, items.get(SLOT_INPUT)) : ItemStack.EMPTY;
        boolean working = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        if (working) {
            if (speed >= MAX_SPEED) {
                level.destroyBlock(worldPosition, false);
                level.explode(
                    null, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, EXPLOSION_POWER, true, Level.ExplosionInteraction.TNT
                );
                return;
            }
            energyStorage.setEnergyStored(energyStorage.getEnergyStored() - POWER_PER_TICK);
            progress += speed * 2;
            if (progress >= DURATION) {
                progress = 0;
                mergeResultIntoSlot(SLOT_OUTPUT, result);
                items.get(SLOT_INPUT).shrink(1);
            }
            setChanged();
        }
        setActive(working);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_INPUT -> Smelting.canSmelt(level, stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.microwave");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MicrowaveMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("speed", speed);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("speed", speed);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        speed = Math.clamp(tag.getInt("speed"), 0, MAX_SPEED);
    }
}
