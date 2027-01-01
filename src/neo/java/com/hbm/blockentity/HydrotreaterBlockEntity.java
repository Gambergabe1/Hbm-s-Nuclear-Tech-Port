package com.hbm.blockentity;

import com.hbm.menu.RefineryMenu;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Takes the sulfur out of oil products with hydrogen. The catalytic converter in it does not wear out. */
public final class HydrotreaterBlockEntity extends AbstractRefineryBlockEntity {
    public static final int SLOT_SPENT_BATTERY = 7;
    public static final int SLOT_CATALYST = 8;
    public static final int SLOT_ADDITIVE_DRAIN = 9;
    public static final int SLOT_ADDITIVE_DRAINED = 10;
    public static final int SLOT_COUNT = 11;

    public HydrotreaterBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_HYDROTREATER.get(), pos, blockState, FluidProcessRecipe.Kind.HYDROTREATING, true,
            SLOT_COUNT, 1_000_000, 10_000, 2
        );
    }

    @Override
    protected boolean tickExtraSlots() {
        return emptyContainerSlot(SLOT_ADDITIVE_DRAIN, SLOT_ADDITIVE_DRAINED, additive) | moveSpentBattery(SLOT_SPENT_BATTERY);
    }

    @Override
    protected boolean hasInputs() {
        return super.hasInputs()
            && isCatalyst(items.get(SLOT_CATALYST))
            && recipe.additive().map(needed -> needed.test(additive.getFluid())).orElse(true);
    }

    @Override
    protected void finishJob() {
        super.finishJob();
        recipe.additive().ifPresent(used -> additive.drain(used.amount(), IFluidHandler.FluidAction.EXECUTE));
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_ADDITIVE_DRAIN || super.canInsert(slot);
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot != SLOT_CATALYST && super.canExtract(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_CATALYST -> isCatalyst(stack);
            case SLOT_ADDITIVE_DRAIN -> FluidUtil.getFluidContained(stack).filter(additive::isFluidValid).isPresent();
            default -> super.canPlaceItem(slot, stack);
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.hydrotreater");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RefineryMenu(RefineryMenu.Kind.HYDROTREATER, containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveTankData(tag, registries);
        tag.put("additive", additive.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        additive.load(registries, tag.getCompound("additive"));
    }
}
