package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.recipe.IngredientMatcher;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * A 4x4 machine that a template tells what to make. It takes ingredients and new templates from a container on one side
 * and puts products and used templates into one on the other side.
 */
public abstract class AbstractTemplateMachineBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int UPGRADE_START = 1;
    public static final int UPGRADE_END = 4;
    public static final int SLOT_TEMPLATE = 4;
    public static final int MAX_POWER = 2_000_000;

    /** Places for containers, as offsets for a machine that faces north. */
    protected static final Vec3i RIGHT_CONTAINER = new Vec3i(-2, 0, 0);
    protected static final Vec3i LEFT_CONTAINER = new Vec3i(3, 0, -1);
    private static final int TRANSFER_INTERVAL = 4;
    private static final int DEFAULT_DURATION = 100;

    private final Vec3i inputContainer;
    private final Vec3i outputContainer;
    private final int inputStart;
    private final int inputEnd;
    private final Supplier<? extends Item> uncutSword;
    private final Supplier<? extends Item> finishedSword;

    /**
     * @param uncutSword what the machine turns into {@code finishedSword} if it lies in the battery slot during a job
     */
    protected AbstractTemplateMachineBlockEntity(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState blockState,
        int slotCount,
        int inputStart,
        int inputEnd,
        Vec3i inputContainer,
        Vec3i outputContainer,
        Supplier<? extends Item> uncutSword,
        Supplier<? extends Item> finishedSword
    ) {
        super(type, pos, blockState, slotCount, MAX_POWER);
        this.inputStart = inputStart;
        this.inputEnd = inputEnd;
        this.inputContainer = inputContainer;
        this.outputContainer = outputContainer;
        this.uncutSword = uncutSword;
        this.finishedSword = finishedSword;
    }

    public abstract boolean isTemplate(ItemStack stack);

    /** What the current template asks for; empty without one. */
    protected abstract List<SizedIngredient> ingredients();

    protected abstract boolean isOutput(int slot);

    protected final List<ItemStack> inputs() {
        return items.subList(inputStart, inputEnd);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot >= inputStart && slot < inputEnd;
    }

    @Override
    protected final boolean canExtract(int slot) {
        return isOutput(slot);
    }

    public static boolean isUpgrade(ItemStack stack) {
        return stack.is(HbmItems.UPGRADE_SPEED_1.get())
            || stack.is(HbmItems.UPGRADE_SPEED_2.get())
            || stack.is(HbmItems.UPGRADE_SPEED_3.get())
            || stack.is(HbmItems.UPGRADE_POWER_1.get())
            || stack.is(HbmItems.UPGRADE_POWER_2.get())
            || stack.is(HbmItems.UPGRADE_POWER_3.get());
    }

    /** @param duration length of the job without upgrades, or 0 without a job */
    protected final void applyUpgrades(int duration) {
        double time = 100.0D;
        double power = 100.0D;
        for (int slot = UPGRADE_START; slot < UPGRADE_END; slot++) {
            ItemStack upgrade = items.get(slot);
            if (upgrade.is(HbmItems.UPGRADE_SPEED_1.get())) {
                time *= 0.75D;
                power *= 3.0D;
            } else if (upgrade.is(HbmItems.UPGRADE_SPEED_2.get())) {
                time *= 0.65D;
                power *= 6.0D;
            } else if (upgrade.is(HbmItems.UPGRADE_SPEED_3.get())) {
                time *= 0.5D;
                power *= 9.0D;
            } else if (upgrade.is(HbmItems.UPGRADE_POWER_1.get())) {
                time *= 1.25D;
                power *= 0.8D;
            } else if (upgrade.is(HbmItems.UPGRADE_POWER_2.get())) {
                time *= 1.5D;
                power *= 0.4D;
            } else if (upgrade.is(HbmItems.UPGRADE_POWER_3.get())) {
                time *= 2.0D;
                power *= 0.2D;
            }
        }
        consumption = Math.max(2, (int) power);
        long scaled = (long) (duration > 0 ? duration : DEFAULT_DURATION) * Math.max(2, (int) time) / 100L;
        maxProgress = (int) Math.clamp(scaled, 1L, Short.MAX_VALUE);
    }

    /** Takes one job's ingredients out of the input slots; the job must have been checked to be possible. */
    protected final void takeIngredients() {
        int[] taken = IngredientMatcher.findConsumption(ingredients(), inputs());
        if (taken != null) {
            for (int i = 0; i < taken.length; i++) {
                items.get(inputStart + i).shrink(taken[i]);
            }
        }
        if (items.get(SLOT_BATTERY).is(uncutSword.get())) {
            items.set(SLOT_BATTERY, new ItemStack(finishedSword.get()));
        }
    }

    protected final void exchangeWithContainers() {
        if (level.getGameTime() % TRANSFER_INTERVAL != 0) {
            return;
        }
        IItemHandler input = containerAt(inputContainer);
        IItemHandler output = containerAt(outputContainer);
        boolean changed = false;
        if (output != null) {
            for (int slot = 0; slot < items.size(); slot++) {
                ItemStack product = items.get(slot);
                if (isOutput(slot) && !product.isEmpty()) {
                    ItemStack rest = ItemHandlerHelper.insertItem(output, product, false);
                    changed |= rest.getCount() != product.getCount();
                    items.set(slot, rest);
                }
            }
        }
        if (input != null) {
            if (!isActive() && output != null) {
                changed |= swapTemplate(input, output);
            }
            for (SizedIngredient ingredient : ingredients()) {
                changed |= pullIngredient(input, ingredient);
            }
        }
        if (changed) {
            setChanged();
        }
    }

    @Nullable
    private IItemHandler containerAt(Vec3i offset) {
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        Direction side = offset.getX() < 0 ? facing.getClockWise() : facing.getCounterClockWise();
        BlockPos pos = worldPosition.offset(AbstractMultiblockMachineBlock.rotate(offset, facing));
        return level.isLoaded(pos) ? level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side) : null;
    }

    /** While idle, takes the next template from the input container and hands the old one to the output container. */
    private boolean swapTemplate(IItemHandler input, IItemHandler output) {
        for (int slot = 0; slot < input.getSlots(); slot++) {
            if (!isTemplate(input.getStackInSlot(slot)) || input.extractItem(slot, 1, true).isEmpty()) {
                continue;
            }
            ItemStack old = items.get(SLOT_TEMPLATE);
            if (!old.isEmpty()) {
                if (!ItemHandlerHelper.insertItem(output, old, true).isEmpty()) {
                    return false;
                }
                ItemHandlerHelper.insertItem(output, old, false);
            }
            items.set(SLOT_TEMPLATE, input.extractItem(slot, 1, false));
            return true;
        }
        return false;
    }

    /** Tops an ingredient up to as many full stacks as one job needs, so that no ingredient can crowd out the others. */
    private boolean pullIngredient(IItemHandler source, SizedIngredient sized) {
        int held = 0;
        for (ItemStack stack : inputs()) {
            if (sized.ingredient().test(stack)) {
                held += stack.getCount();
            }
        }
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack available = source.getStackInSlot(slot);
            if (available.isEmpty() || !sized.ingredient().test(available)) {
                continue;
            }
            int stackSize = available.getMaxStackSize();
            int wanted = Math.min((sized.count() + stackSize - 1) / stackSize * stackSize - held, stackSize);
            if (wanted <= 0) {
                return false;
            }
            ItemStack offered = source.extractItem(slot, wanted, true);
            int accepted = offered.getCount() - store(offered, true).getCount();
            if (accepted > 0) {
                store(source.extractItem(slot, accepted, false), false);
                return true;
            }
        }
        return false;
    }

    private ItemStack store(ItemStack stack, boolean simulate) {
        ItemStack rest = stack;
        for (boolean onlyMatching : new boolean[] {true, false}) {
            for (int slot = inputStart; slot < inputEnd && !rest.isEmpty(); slot++) {
                if (items.get(slot).isEmpty() != onlyMatching) {
                    rest = getItemHandler().insertItem(slot, rest, simulate);
                }
            }
        }
        return rest;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack) || stack.is(uncutSword.get());
        }
        if (slot < UPGRADE_END) {
            return isUpgrade(stack);
        }
        if (slot == SLOT_TEMPLATE) {
            return isTemplate(stack);
        }
        return !isOutput(slot);
    }
}
