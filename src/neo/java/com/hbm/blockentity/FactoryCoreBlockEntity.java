package com.hbm.blockentity;

import com.hbm.block.FactoryCoreBlock;
import com.hbm.factory.FactoryTier;
import com.hbm.menu.FactoryMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;

/** Smelts several stacks at once. With an energy cluster in it, it becomes faster with each item. */
public final class FactoryCoreBlockEntity extends AbstractPoweredMachineBlockEntity implements HatchedCore {
    public static final int QUEUE = 9;
    public static final int DURATION = 400;

    private static final int CHECK_INTERVAL = 20;
    private static final int SOUND_INTERVAL = 50;
    private static final int SLOWDOWN_CHANCE = 10;

    private final FactoryTier tier;
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> recipes = RecipeManager.createCheck(RecipeType.SMELTING);
    private boolean checked;
    private boolean complete;
    private int speed = 1;

    public FactoryCoreBlockEntity(BlockPos pos, BlockState blockState) {
        this(pos, blockState, ((FactoryCoreBlock) blockState.getBlock()).tier());
    }

    private FactoryCoreBlockEntity(BlockPos pos, BlockState blockState, FactoryTier tier) {
        super(HbmBlockEntityTypes.FACTORY_CORE.get(), pos, blockState, slotCount(tier), tier.powerCapacity());
        this.tier = tier;
        maxProgress = DURATION;
    }

    /** First the queue, then what is being smelted, its results, the finished items, and the cluster. */
    public static int slotCount(FactoryTier tier) {
        return clusterSlot(tier) + 1;
    }

    public static int resultSlot(FactoryTier tier) {
        return QUEUE + tier.lanes();
    }

    public static int outputSlot(FactoryTier tier) {
        return QUEUE + 2 * tier.lanes();
    }

    public static int clusterSlot(FactoryTier tier) {
        return 2 * QUEUE + 2 * tier.lanes();
    }

    public FactoryTier tier() {
        return tier;
    }

    @Override
    public boolean isComplete() {
        return complete;
    }

    @Override
    protected int option() {
        return speed;
    }

    private ItemStack resultOf(ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return stack.isEmpty() ? ItemStack.EMPTY : recipes.getRecipeFor(input, level).map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    @Override
    public void serverTick() {
        if (!checked || level.getGameTime() % CHECK_INTERVAL == 0) {
            checked = true;
            complete = tier.pattern().isComplete(level, worldPosition, Direction.NORTH);
        }
        if (!complete) {
            setActive(false);
            return;
        }
        boolean clustered = items.get(clusterSlot(tier)).is(tier.cluster());
        if (!clustered) {
            speed = 1;
        }
        moveItems();
        long cost = (long) speed * tier.powerPerStep();
        boolean working = energyStorage.getEnergyStored() >= cost && canSmelt();
        setActive(working);
        if (working) {
            energyStorage.setEnergyStored(energyStorage.getEnergyStored() - (int) cost);
            progress += speed;
            if (progress >= DURATION) {
                progress = 0;
                smelt();
                speed = clustered ? Math.min(speed + 1, tier.maxSpeed()) : 1;
            }
            if (level.getGameTime() % SOUND_INTERVAL == 0) {
                level.playSound(null, worldPosition, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, tier == FactoryTier.TITANIUM ? 0.75F : 1.0F, 0.5F);
            }
        } else {
            progress = 0;
            if (speed > 1 && level.random.nextInt(SLOWDOWN_CHANCE) == 0) {
                speed--;
            }
        }
        setChanged();
    }

    private void moveItems() {
        for (int lane = 0; lane < tier.lanes(); lane++) {
            ItemStack result = items.get(resultSlot(tier) + lane);
            if (!result.isEmpty() && mergeResultIntoRange(outputSlot(tier), outputSlot(tier) + QUEUE, result)) {
                items.set(resultSlot(tier) + lane, ItemStack.EMPTY);
            }
            if (!items.get(QUEUE + lane).isEmpty()) {
                continue;
            }
            for (int slot = 0; slot < QUEUE; slot++) {
                if (!items.get(slot).isEmpty()) {
                    items.set(QUEUE + lane, items.get(slot));
                    items.set(slot, ItemStack.EMPTY);
                    break;
                }
            }
        }
    }

    private boolean canSmelt(int lane) {
        return canMergeResultIntoSlot(resultSlot(tier) + lane, resultOf(items.get(QUEUE + lane)));
    }

    private boolean canSmelt() {
        for (int lane = 0; lane < tier.lanes(); lane++) {
            if (canSmelt(lane)) {
                return true;
            }
        }
        return false;
    }

    private void smelt() {
        for (int lane = 0; lane < tier.lanes(); lane++) {
            if (canSmelt(lane)) {
                ItemStack input = items.get(QUEUE + lane);
                mergeResultIntoSlot(resultSlot(tier) + lane, resultOf(input));
                input.shrink(1);
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < QUEUE;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= outputSlot(tier) && slot < clusterSlot(tier);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == clusterSlot(tier) ? stack.is(tier.cluster()) : slot < resultSlot(tier) && !resultOf(stack).isEmpty();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(tier == FactoryTier.TITANIUM ? "container.factoryTitanium" : "container.factoryAdvanced");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FactoryMenu(containerId, inventory, this, menuData, tier);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("speed", speed);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        speed = Math.max(1, tag.getInt("speed"));
    }
}
