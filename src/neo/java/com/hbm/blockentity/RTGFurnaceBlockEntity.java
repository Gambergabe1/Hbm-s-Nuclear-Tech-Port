package com.hbm.blockentity;

import com.hbm.item.RTGPelletItem;
import com.hbm.machine.Smelting;
import com.hbm.menu.RTGFurnaceMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A furnace that never runs out of fuel; three pellets heat it. */
public final class RTGFurnaceBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int FIRST_PELLET_SLOT = 1;
    public static final int SLOT_OUTPUT = 4;
    public static final int SLOT_COUNT = 5;
    private static final int HEAT_PER_ITEM = 3_000;

    private int heat;

    public RTGFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_RTG_FURNACE.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = HEAT_PER_ITEM;
    }

    @Override
    public void serverTick() {
        heat = RTGPelletItem.tickAll(items.subList(FIRST_PELLET_SLOT, SLOT_OUTPUT));
        ItemStack result = heat > 0 ? Smelting.result(level, items.get(SLOT_INPUT)) : ItemStack.EMPTY;
        boolean working = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        progress = working ? progress + heat : 0;
        if (progress >= HEAT_PER_ITEM) {
            progress = 0;
            mergeResultIntoSlot(SLOT_OUTPUT, result);
            items.get(SLOT_INPUT).shrink(1);
        }
        if (heat > 0) {
            setChanged();
        }
        setActive(working);
        setLit(working);
    }

    private static boolean isPelletSlot(int slot) {
        return slot >= FIRST_PELLET_SLOT && slot < SLOT_OUTPUT;
    }

    @Override
    protected int option() {
        return heat;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || isPelletSlot(slot) && !(items.get(slot).getItem() instanceof RTGPelletItem);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT ? level == null || Smelting.canSmelt(level, stack) : isPelletSlot(slot) && stack.getItem() instanceof RTGPelletItem;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rtgFurnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RTGFurnaceMenu(containerId, inventory, this, menuData);
    }
}
