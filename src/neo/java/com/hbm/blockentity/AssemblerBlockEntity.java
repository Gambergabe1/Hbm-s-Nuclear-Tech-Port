package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.menu.AssemblerMenu;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AssemblerBlockEntity extends AbstractProcessorMachineBlockEntity {
    public static final int SLOT_BATTERY = 0;
    public static final int UPGRADE_START = 1;
    public static final int UPGRADE_END = 4;
    public static final int SLOT_TEMPLATE = 4;
    public static final int SLOT_OUTPUT = 5;
    public static final int INPUT_START = 6;
    public static final int INPUT_END = INPUT_START + AssemblerRecipe.MAX_INGREDIENTS;
    public static final int SLOT_COUNT = INPUT_END;
    public static final int MAX_POWER = 2_000_000;
    public static final int DATA_COUNT = 5;

    /** Containers beside the machine, as offsets for a machine that faces north. */
    private static final Vec3i INPUT_CONTAINER = new Vec3i(-2, 0, 0);
    private static final Vec3i OUTPUT_CONTAINER = new Vec3i(3, 0, -1);
    private static final int TRANSFER_INTERVAL = 4;

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < INPUT_START ? stack : super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_OUTPUT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    /** Menu values travel as shorts, so the charge is split in two. */
    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> energyStorage.getEnergyStored() >>> 16;
                case 2 -> progress;
                case 3 -> maxProgress;
                case 4 -> active ? 1 : 0;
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

    private int maxProgress = AssemblerRecipe.DEFAULT_DURATION;
    private int consumption = 100;
    private boolean active;
    /** What the machine is set to make; kept on the client too, where it is shown on the table. */
    private ItemStack product = ItemStack.EMPTY;

    public AssemblerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_ASSEMBLER.get(), pos, blockState, SLOT_COUNT, MAX_POWER, MAX_POWER, 0);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public boolean isActive() {
        return active;
    }

    public ItemStack getProduct() {
        return product;
    }

    public void serverTick() {
        AssemblerRecipe recipe = getRecipe();
        applyUpgrades(recipe);
        setProduct(recipe == null ? ItemStack.EMPTY : recipe.result());
        tickProcessorMachine();
        if (level.getGameTime() % TRANSFER_INTERVAL == 0) {
            exchangeWithContainers(recipe);
        }
    }

    @Nullable
    private AssemblerRecipe getRecipe() {
        return level == null ? null : AssemblyTemplateItem.getRecipe(items.get(SLOT_TEMPLATE), level.getRecipeManager());
    }

    private void applyUpgrades(@Nullable AssemblerRecipe recipe) {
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
        int duration = recipe == null ? AssemblerRecipe.DEFAULT_DURATION : recipe.duration();
        maxProgress = (int) Math.max(1, Math.min(Short.MAX_VALUE, (long) duration * Math.max(2, (int) time) / 100L));
    }

    public static boolean isUpgrade(ItemStack stack) {
        return stack.is(HbmItems.UPGRADE_SPEED_1.get())
            || stack.is(HbmItems.UPGRADE_SPEED_2.get())
            || stack.is(HbmItems.UPGRADE_SPEED_3.get())
            || stack.is(HbmItems.UPGRADE_POWER_1.get())
            || stack.is(HbmItems.UPGRADE_POWER_2.get())
            || stack.is(HbmItems.UPGRADE_POWER_3.get());
    }

    private List<ItemStack> inputs() {
        return items.subList(INPUT_START, INPUT_END);
    }

    @Override
    protected ItemStack getCurrentResult() {
        AssemblerRecipe recipe = getRecipe();
        return recipe != null && recipe.findConsumption(inputs()) != null ? recipe.result().copy() : ItemStack.EMPTY;
    }

    @Override
    protected boolean canProcessResult(ItemStack result) {
        return canMergeResultIntoSlot(SLOT_OUTPUT, result);
    }

    @Override
    protected void completeProcessing(ItemStack result) {
        AssemblerRecipe recipe = getRecipe();
        int[] taken = recipe == null ? null : recipe.findConsumption(inputs());
        if (taken == null) {
            return;
        }
        for (int i = 0; i < taken.length; i++) {
            items.get(INPUT_START + i).shrink(taken[i]);
        }
        mergeResultIntoSlot(SLOT_OUTPUT, result);
        if (items.get(SLOT_BATTERY).is(HbmItems.METEORITE_SWORD_ALLOYED.get())) {
            items.set(SLOT_BATTERY, HbmItems.METEORITE_SWORD_MACHINED.toStack());
        }
    }

    /** Running out of power or output space pauses the job; taking ingredients away cancels it. */
    @Override
    protected int getBlockedProgress(int currentProgress) {
        return currentProgress > 0 && getCurrentResult().isEmpty() ? 0 : currentProgress;
    }

    @Override
    protected void onProcessingStateChanged(boolean nowActive) {
        if (active != nowActive) {
            active = nowActive;
            syncToClients();
        }
    }

    private void setProduct(ItemStack newProduct) {
        if (!ItemStack.isSameItemSameComponents(product, newProduct)) {
            product = newProduct.copyWithCount(1);
            syncToClients();
        }
    }

    private void exchangeWithContainers(@Nullable AssemblerRecipe recipe) {
        IItemHandler input = containerAt(INPUT_CONTAINER);
        IItemHandler output = containerAt(OUTPUT_CONTAINER);
        boolean changed = false;
        if (output != null && !items.get(SLOT_OUTPUT).isEmpty()) {
            ItemStack rest = ItemHandlerHelper.insertItem(output, items.get(SLOT_OUTPUT), false);
            changed = rest.getCount() != items.get(SLOT_OUTPUT).getCount();
            items.set(SLOT_OUTPUT, rest);
        }
        if (input != null) {
            if (!active && output != null) {
                changed |= swapTemplate(input, output);
            }
            if (recipe != null) {
                for (SizedIngredient ingredient : recipe.sizedIngredients()) {
                    changed |= pullIngredient(input, ingredient);
                }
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
            if (!(input.getStackInSlot(slot).getItem() instanceof AssemblyTemplateItem) || input.extractItem(slot, 1, true).isEmpty()) {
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
            for (int slot = INPUT_START; slot < INPUT_END && !rest.isEmpty(); slot++) {
                if (items.get(slot).isEmpty() != onlyMatching) {
                    rest = itemHandler.insertItem(slot, rest, simulate);
                }
            }
        }
        return rest;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack) || stack.is(HbmItems.METEORITE_SWORD_ALLOYED.get());
        }
        if (slot < UPGRADE_END) {
            return isUpgrade(stack);
        }
        if (slot == SLOT_TEMPLATE) {
            return stack.getItem() instanceof AssemblyTemplateItem;
        }
        return slot != SLOT_OUTPUT;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.assembler");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new AssemblerMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected int getBatterySlot() {
        return SLOT_BATTERY;
    }

    @Override
    protected int getMaxProgress() {
        return maxProgress;
    }

    @Override
    protected int getPowerPerTick() {
        return consumption;
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("active", active);
        tag.put("product", product.saveOptional(registries));
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadProcessorMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        active = tag.getBoolean("active");
        product = ItemStack.parseOptional(registries, tag.getCompound("product"));
    }
}
