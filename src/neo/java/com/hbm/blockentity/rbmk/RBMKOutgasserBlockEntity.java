package com.hbm.blockentity.rbmk;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.config.RBMKConfig;
import com.hbm.menu.rbmk.RBMKOutgasserMenu;
import com.hbm.rbmk.NeutronType;
import com.hbm.recipe.OutgassingRecipe;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Absorbs flux to irradiate what is inside. Slow neutrons are five times as useful as fast ones. */
public class RBMKOutgasserBlockEntity extends AbstractRBMKBlockEntity implements Container, MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_COUNT = 2;
    public static final int GAS_CAPACITY = 64_000;
    /** Menu values: progress and required flux in two halves each, the gas, its amount in two halves. */
    public static final int DATA_COUNT = 7;

    private static final int EXPORT_INTERVAL = 10;
    private static final double FAST_FLUX_MODIFIER = 0.2D;
    private static final double ACTIVATION_PER_FLUX = 0.001D;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final HbmFluidTank gas = new HbmFluidTank(GAS_CAPACITY).setChangeListener(this::setChanged);
    private double progress;
    private double receivedFlux;
    private double lastFlux;
    private int required;

    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(), List.of(gas));

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == SLOT_INPUT ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_OUTPUT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) progress & 0xFFFF;
                case 1 -> (int) progress >>> 16;
                case 2 -> required & 0xFFFF;
                case 3 -> required >>> 16;
                case 4 -> BuiltInRegistries.FLUID.getId(gas.getFluid().getFluid());
                case 5 -> gas.getFluidAmount() & 0xFFFF;
                default -> gas.getFluidAmount() >>> 16;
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

    public RBMKOutgasserBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_OUTGASSER_BE.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Nullable
    private static OutgassingRecipe findRecipe(@Nullable Level level, ItemStack stack) {
        return level == null || stack.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.OUTGASSING_TYPE.get(), new SingleRecipeInput(stack), level)
            .map(holder -> holder.value())
            .orElse(null);
    }

    public static boolean isIngredient(@Nullable Level level, ItemStack stack) {
        return findRecipe(level, stack) != null;
    }

    public void receiveFlux(NeutronType type, double flux) {
        receivedFlux += (type == NeutronType.FAST ? flux * FAST_FLUX_MODIFIER : flux) * RBMKConfig.outgasserModifier();
    }

    @Override
    public void serverTick() {
        lastFlux = receivedFlux;
        receivedFlux = 0.0D;
        ItemStack input = items.get(SLOT_INPUT);
        OutgassingRecipe recipe = findRecipe(level, input);
        required = recipe == null ? 0 : recipe.flux();
        if (recipe == null || !hasRoomFor(recipe)) {
            progress = 0.0D;
            if (recipe == null && lastFlux > 0.0D) {
                activate(input);
            }
        } else {
            progress += lastFlux;
            if (progress > recipe.flux()) {
                progress = 0.0D;
                finish(recipe);
            }
        }
        if (!gas.isEmpty() && level.getGameTime() % EXPORT_INTERVAL == 0L) {
            exportFluid(gas, fluidHandler);
        }
        super.serverTick();
    }

    private boolean hasRoomFor(OutgassingRecipe recipe) {
        ItemStack output = items.get(SLOT_OUTPUT);
        ItemStack result = recipe.result();
        boolean itemFits = result.isEmpty() || output.isEmpty()
            || ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize();
        return itemFits && recipe.fluidResult().map(fluid -> gas.fill(fluid, IFluidHandler.FluidAction.SIMULATE) == fluid.getAmount()).orElse(true);
    }

    private void finish(OutgassingRecipe recipe) {
        items.get(SLOT_INPUT).shrink(1);
        recipe.fluidResult().map(FluidStack::copy).ifPresent(fluid -> gas.fill(fluid, IFluidHandler.FluidAction.EXECUTE));
        if (items.get(SLOT_OUTPUT).isEmpty()) {
            items.set(SLOT_OUTPUT, recipe.result().copy());
        } else {
            items.get(SLOT_OUTPUT).grow(recipe.result().getCount());
        }
    }

    /** Single items that are good for nothing else become radioactive for a while. */
    private void activate(ItemStack stack) {
        if (stack.getCount() == 1 && HbmDataMaps.hazards(stack).radiation() <= 0.0F) {
            stack.set(HbmDataComponents.ITEM_RADIATION, stack.getOrDefault(HbmDataComponents.ITEM_RADIATION, 0.0F) + (float) (lastFlux * ACTIVATION_PER_FLUX));
        }
    }

    @Override
    protected void onMelt(ServerLevel level, int reduce) {
        launchDebris(level, HbmItems.DEBRIS_METAL, 4 + level.random.nextInt(2));
        super.onMelt(level, reduce);
    }

    @Override
    public void writeConsoleData(CompoundTag tag) {
        tag.putInt("gas", gas.getFluidAmount());
        tag.putInt("max_gas", gas.getCapacity());
        tag.putDouble("used_flux", lastFlux);
        tag.putDouble("progress", progress);
        tag.putDouble("max_progress", required);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        gas.load(registries, tag.getCompound("gas"));
        progress = tag.getDouble("progress");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.put("gas", gas.save(registries, new CompoundTag()));
        tag.putDouble("progress", progress);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.rbmkOutgasser");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RBMKOutgasserMenu(containerId, inventory, this, data);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        setChanged();
    }

    /** For hoppers and pipes. Players may put anything in, which makes it radioactive. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT && isIngredient(level, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player, RBMKColumnBlock.HEIGHT + 4.0F);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }
}
