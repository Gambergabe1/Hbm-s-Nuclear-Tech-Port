package com.hbm.menu;

import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;

/** Four slots to craft in. It stays open for as long as the player has the book. */
public final class BoxcarsBookMenu extends AbstractContainerMenu {
    private static final int GRID_SIZE = 2;
    private static final int INVENTORY_START = 1 + GRID_SIZE * GRID_SIZE;
    private static final int HOTBAR_START = INVENTORY_START + 27;
    private static final int INVENTORY_END = HOTBAR_START + 9;

    private final Level level;
    private final CraftingContainer grid = new TransientCraftingContainer(this, GRID_SIZE, GRID_SIZE);
    private final ResultContainer result = new ResultContainer();

    public BoxcarsBookMenu(int containerId, Inventory playerInventory) {
        super(HbmMenuTypes.BOOK_OF_BOXCARS.get(), containerId);
        level = playerInventory.player.level();
        addSlot(new OutputSlot(result, 0, 124, 35) {
            @Override
            public void onTake(Player player, ItemStack stack) {
                useIngredients(player);
                super.onTake(player, stack);
            }
        });
        for (int slot = 0; slot < GRID_SIZE * GRID_SIZE; slot++) {
            addSlot(new Slot(grid, slot, 30 + slot % GRID_SIZE * 36, 17 + slot / GRID_SIZE * 36));
        }
        for (int slot = 0; slot < 27; slot++) {
            addSlot(new Slot(playerInventory, slot + 9, 8 + slot % 9 * 18, 84 + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            addSlot(new Slot(playerInventory, slot, 8 + slot * 18, 142));
        }
    }

    public boolean hasResult() {
        return getSlot(0).hasItem();
    }

    @Override
    public void slotsChanged(Container container) {
        if (!level.isClientSide) {
            CraftingInput input = grid.asCraftInput();
            result.setItem(0, level.getRecipeManager().getRecipeFor(HbmRecipeSerializers.BOOK_CRAFTING_TYPE.get(), input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .orElse(ItemStack.EMPTY));
            broadcastChanges();
        }
    }

    private void useIngredients(Player player) {
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack remainder = grid.getItem(slot).getCraftingRemainingItem();
            grid.removeItem(slot, 1);
            if (!remainder.isEmpty()) {
                if (grid.getItem(slot).isEmpty()) {
                    grid.setItem(slot, remainder);
                } else if (!player.getInventory().add(remainder)) {
                    player.drop(remainder, false);
                }
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = getSlot(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack moved = stack.copy();
        boolean success;
        if (index < INVENTORY_START) {
            success = moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, index == 0);
        } else if (index < HOTBAR_START) {
            success = moveItemStackTo(stack, 1, INVENTORY_START, false) || moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false);
        } else {
            success = moveItemStackTo(stack, 1, INVENTORY_START, false) || moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false);
        }
        if (!success) {
            return ItemStack.EMPTY;
        }
        slot.onQuickCraft(stack, moved);
        slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
        slot.onTake(player, moved);
        return moved;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!level.isClientSide) {
            clearContainer(player, grid);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getInventory().contains(stack -> stack.is(HbmItems.BOOK_OF_BOXCARS));
    }
}
