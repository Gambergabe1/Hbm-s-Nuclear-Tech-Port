package com.hbm.blockentity;

import com.hbm.block.BlastFurnaceBlock;
import com.hbm.menu.BlastFurnaceMenu;
import com.hbm.recipe.AlloyRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class BlastFurnaceBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_FIRST = 0;
    public static final int SLOT_SECOND = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_COUNT = 4;
    public static final int MAX_FUEL = 12_800;
    public static final int MAX_PROGRESS = 400;
    public static final int DATA_COUNT = 3;
    private static final int EXTENDED_SPEED = 3;

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            // Keeps a hopper from filling both input slots with the same metal.
            if (slot <= SLOT_SECOND && ItemStack.isSameItem(items.get(SLOT_SECOND - slot), stack)) {
                return stack;
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_OUTPUT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> fuel;
                case 1 -> progress;
                case 2 -> active ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    private int fuel;
    private int progress;
    private boolean active;

    public BlastFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_DIFURNACE.get(), pos, blockState, SLOT_COUNT);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public void serverTick() {
        boolean changed = refuel();
        // The fire cannot be put out: fuel burns down whether there is work or not.
        if (fuel > 0) {
            fuel--;
            changed = true;
        }
        ItemStack result = fuel > 0 ? getCurrentResult() : ItemStack.EMPTY;
        active = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        if (active) {
            progress += getBlockState().getValue(BlastFurnaceBlock.EXTENDED) ? EXTENDED_SPEED : 1;
            if (progress >= MAX_PROGRESS) {
                progress = 0;
                mergeResultIntoSlot(SLOT_OUTPUT, result);
                items.get(SLOT_FIRST).shrink(1);
                items.get(SLOT_SECOND).shrink(1);
            }
            changed = true;
        } else if (progress > 0) {
            progress = 0;
            changed = true;
        }
        if (getBlockState().getValue(BlastFurnaceBlock.LIT) != active) {
            level.setBlock(worldPosition, getBlockState().setValue(BlastFurnaceBlock.LIT, active), Block.UPDATE_CLIENTS);
        }
        if (changed) {
            setChanged();
        }
    }

    private boolean refuel() {
        ItemStack stack = items.get(SLOT_FUEL);
        int ticks = HbmDataMaps.blastFurnaceFuel(stack);
        if (ticks <= 0 || fuel > MAX_FUEL - ticks) {
            return false;
        }
        fuel += ticks;
        ItemStack remainder = stack.getCraftingRemainingItem();
        stack.shrink(1);
        if (stack.isEmpty()) {
            items.set(SLOT_FUEL, remainder);
        }
        return true;
    }

    private ItemStack getCurrentResult() {
        ItemStack first = items.get(SLOT_FIRST);
        ItemStack second = items.get(SLOT_SECOND);
        if (first.isEmpty() || second.isEmpty()) {
            return ItemStack.EMPTY;
        }
        AlloyRecipe.Input input = new AlloyRecipe.Input(first, second);
        return level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.ALLOYING_TYPE.get(), input, level)
            .map(holder -> holder.value().assemble(input, level.registryAccess()))
            .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_OUTPUT -> false;
            case SLOT_FUEL -> HbmDataMaps.blastFurnaceFuel(stack) > 0;
            default -> true;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.diFurnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BlastFurnaceMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void loadMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        fuel = tag.getInt("fuel");
        progress = tag.getInt("progress");
    }

    @Override
    protected void saveMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("fuel", fuel);
        tag.putInt("progress", progress);
    }
}
