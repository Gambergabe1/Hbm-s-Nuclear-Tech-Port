package com.hbm.blockentity.furnace;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.NuclearFurnaceMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Burns whatever breeding reactors run on, and anything else that is very radioactive. */
public final class NuclearFurnaceBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** There is no battery. */
    public static final int SLOT_FUEL = 0;
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    private static final int DURATION = 30;
    private static final int OPERATIONS_PER_HEAT = 5;
    /** What the square root of the radiation has to exceed. */
    private static final int MIN_RADIATION = 7;

    /** How many items can still be smelted. */
    private int operations;

    public NuclearFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_NUKE_FURNACE.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = DURATION;
    }

    /** How many items the fuel can smelt. */
    public static int operations(ItemStack fuel) {
        if (fuel.isEmpty()) {
            return 0;
        }
        HbmDataMaps.BreederFuel breederFuel = HbmDataMaps.breederFuel(fuel);
        return breederFuel != null
            ? breederFuel.heat() * breederFuel.operations() * OPERATIONS_PER_HEAT
            : (int) Math.max(0.0D, Math.sqrt(HbmDataMaps.radiation(fuel)) - MIN_RADIATION);
    }

    @Override
    public void serverTick() {
        ItemStack fuel = items.get(SLOT_FUEL);
        if (operations == 0 && operations(fuel) > 0) {
            operations = operations(fuel);
            ItemStack remainder = fuel.getCraftingRemainingItem();
            fuel.shrink(1);
            if (fuel.isEmpty()) {
                items.set(SLOT_FUEL, remainder);
            }
            setChanged();
        }
        ItemStack result = operations > 0 ? Smelting.result(level, items.get(SLOT_INPUT)) : ItemStack.EMPTY;
        boolean working = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        progress = working ? progress + 1 : 0;
        if (progress >= DURATION) {
            progress = 0;
            operations--;
            mergeResultIntoSlot(SLOT_OUTPUT, result);
            items.get(SLOT_INPUT).shrink(1);
        }
        if (working) {
            setChanged();
        }
        setActive(working);
        setLit(working);
    }

    @Override
    protected int option() {
        return operations;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || slot == SLOT_FUEL && operations(items.get(slot)) == 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_FUEL ? operations(stack) > 0 : slot == SLOT_INPUT && Smelting.canSmelt(level, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.nukeFurnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new NuclearFurnaceMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("operations", operations);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        operations = tag.getInt("operations");
    }
}
