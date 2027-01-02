package com.hbm.blockentity.furnace;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.block.furnace.ArcFurnaceBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.ArcFurnaceMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Smelts an item a second with power, and wears out three electrodes while doing so. */
public final class ArcFurnaceBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int FIRST_ELECTRODE_SLOT = 3;
    public static final int SLOT_COUNT = 6;
    public static final int MAX_POWER = 50_000;
    private static final int POWER_PER_TICK = 250;
    private static final int DURATION = 20;

    public ArcFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_ARC_FURNACE.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = DURATION;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        boolean complete = hasElectrodes();
        ItemStack result = complete && energyStorage.getEnergyStored() >= POWER_PER_TICK ? Smelting.result(level, items.get(SLOT_INPUT)) : ItemStack.EMPTY;
        boolean working = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        progress = working ? progress + 1 : 0;
        if (working) {
            energyStorage.setEnergyStored(energyStorage.getEnergyStored() - POWER_PER_TICK);
            setChanged();
        }
        if (progress >= DURATION) {
            progress = 0;
            mergeResultIntoSlot(SLOT_OUTPUT, result);
            items.get(SLOT_INPUT).shrink(1);
            wearElectrodes();
        }
        setActive(working);
        BlockState state = getBlockState();
        BlockState shown = state.setValue(ArcFurnaceBlock.LIT, working).setValue(ArcFurnaceBlock.RODS, hasElectrodes());
        if (shown != state) {
            level.setBlock(worldPosition, shown, Block.UPDATE_ALL);
        }
    }

    private boolean hasElectrodes() {
        return items.subList(FIRST_ELECTRODE_SLOT, SLOT_COUNT).stream().allMatch(stack -> stack.is(HbmTags.ARC_ELECTRODES));
    }

    /** Those that cannot be damaged last forever. */
    private void wearElectrodes() {
        for (int slot = FIRST_ELECTRODE_SLOT; slot < SLOT_COUNT; slot++) {
            ItemStack electrode = items.get(slot);
            if (!electrode.isDamageableItem()) {
                continue;
            }
            if (electrode.getDamageValue() < electrode.getMaxDamage() - 1) {
                electrode.setDamageValue(electrode.getDamageValue() + 1);
            } else {
                items.set(slot, new ItemStack(HbmItems.ARC_ELECTRODE_BURNT.get()));
            }
        }
    }

    private static boolean isElectrodeSlot(int slot) {
        return slot >= FIRST_ELECTRODE_SLOT && slot < SLOT_COUNT;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || isElectrodeSlot(slot) && !items.get(slot).is(HbmTags.ARC_ELECTRODES);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_INPUT -> Smelting.canSmelt(level, stack);
            default -> isElectrodeSlot(slot) && stack.is(HbmTags.ARC_ELECTRODES);
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.arcFurnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ArcFurnaceMenu(containerId, inventory, this, menuData);
    }
}
