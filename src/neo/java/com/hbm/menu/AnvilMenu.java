package com.hbm.menu;

import com.hbm.block.AnvilBlock;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.AnvilConstructionRecipe;
import com.hbm.recipe.AnvilSmithingRecipe;
import com.hbm.recipe.IngredientMatcher;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/** Two slots to work things together in, and a list of things to make straight from the inventory. */
public final class AnvilMenu extends AbstractContainerMenu {
    private static final int SLOT_RESULT = 2;
    private static final int INVENTORY_START = 3;
    private static final int INVENTORY_END = INVENTORY_START + 36;

    private final int tier;
    private final Level level;
    private final ContainerLevelAccess access;
    private final ResultContainer result = new ResultContainer();
    private final Container input = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };

    public AnvilMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(containerId, playerInventory, buffer.readVarInt(), ContainerLevelAccess.NULL);
    }

    public AnvilMenu(int containerId, Inventory playerInventory, int tier, ContainerLevelAccess access) {
        super(HbmMenuTypes.ANVIL.get(), containerId);
        this.tier = tier;
        this.level = playerInventory.player.level();
        this.access = access;
        addSlot(new Slot(input, 0, 17, 27));
        addSlot(new Slot(input, 1, 53, 27));
        addSlot(new OutputSlot(result, 0, 89, 27) {
            @Override
            public void onTake(Player player, ItemStack stack) {
                useInputs();
                super.onTake(player, stack);
            }
        });
        for (int slot = 0; slot < 27; slot++) {
            addSlot(new Slot(playerInventory, slot + 9, 8 + slot % 9 * 18, 140 + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            addSlot(new Slot(playerInventory, slot, 8 + slot * 18, 198));
        }
    }

    public int getTier() {
        return tier;
    }

    @Nullable
    private AnvilSmithingRecipe findRecipe() {
        return level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.ANVIL_SMITHING_TYPE.get(), new AnvilSmithingRecipe.Input(input.getItem(0), input.getItem(1), tier), level)
            .map(RecipeHolder::value)
            .orElse(null);
    }

    @Override
    public void slotsChanged(Container container) {
        if (!level.isClientSide) {
            result.setItem(0, makeResult(input.getItem(0), input.getItem(1)));
            broadcastChanges();
        }
    }

    private ItemStack makeResult(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty()) {
            return ItemStack.EMPTY;
        }
        AnvilSmithingRecipe recipe = findRecipe();
        if (recipe != null) {
            return recipe.assemble(new AnvilSmithingRecipe.Input(left, right, tier), level.registryAccess());
        }
        if (right.is(HbmItems.PLAN_C) && left.has(DataComponents.FOOD)) {
            ItemStack poisoned = left.copyWithCount(1);
            poisoned.set(HbmDataComponents.POISONED, Unit.INSTANCE);
            return poisoned;
        }
        if (right.is(Items.NAME_TAG) && right.has(DataComponents.CUSTOM_NAME)) {
            ItemStack named = left.copyWithCount(1);
            named.set(DataComponents.CUSTOM_NAME, right.get(DataComponents.CUSTOM_NAME));
            return named;
        }
        return ItemStack.EMPTY;
    }

    private void useInputs() {
        AnvilSmithingRecipe recipe = findRecipe();
        ItemStack left = input.getItem(0);
        ItemStack right = input.getItem(1);
        if (recipe == null || !recipe.pattern()) {
            left.shrink(recipe == null ? 1 : recipe.left().count());
        }
        right.shrink(recipe == null ? 1 : recipe.right().count());
        input.setChanged();
    }

    /** Makes something from what the player carries, as often as asked or as long as the ingredients last. */
    public void construct(Player player, AnvilConstructionRecipe recipe, int times) {
        if (!recipe.worksOn(tier)) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < times; i++) {
            int[] used = IngredientMatcher.findConsumption(recipe.sizedIngredients(), inventory.items);
            if (used == null) {
                break;
            }
            for (int slot = 0; slot < used.length; slot++) {
                inventory.items.get(slot).shrink(used[slot]);
            }
            for (ItemStack made : recipe.roll(player.getRandom())) {
                made.onCraftedBy(level, player, made.getCount());
                if (!inventory.add(made)) {
                    player.drop(made, false);
                }
            }
        }
        inventory.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((world, pos) -> world.getBlockState(pos).getBlock() instanceof AnvilBlock block
            && block.tier() == tier && player.canInteractWithBlock(pos, 4.0D), true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((world, pos) -> clearContainer(player, input));
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index < INVENTORY_START ? !moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true) : !moveItemStackTo(stack, 0, SLOT_RESULT, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, before);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        if (index == SLOT_RESULT && !stack.isEmpty()) {
            player.drop(stack, false);
        }
        return before;
    }
}
