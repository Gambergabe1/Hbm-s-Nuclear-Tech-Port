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
import net.minecraft.world.level.block.state.BlockState;

/** Splits hot oil into four products and sometimes a solid one. */
public final class RefineryBlockEntity extends AbstractRefineryBlockEntity {
    public static final int SLOT_BYPRODUCT = 11;
    public static final int SLOT_COUNT = 12;

    private static final int MAX_POWER = 1_000;
    private static final int RUNS_PER_BYPRODUCT = 50;

    private int runs;

    public RefineryBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_REFINERY.get(), pos, blockState, FluidProcessRecipe.Kind.REFINING, false, SLOT_COUNT, MAX_POWER, 5, 1);
    }

    /** A full byproduct slot does not stop the refinery; the next one is made as soon as there is space. */
    @Override
    protected void finishJob() {
        super.finishJob();
        runs = Math.min(runs + 1, RUNS_PER_BYPRODUCT);
        if (runs == RUNS_PER_BYPRODUCT && (recipe.byproduct().isEmpty() || canMergeResultIntoSlot(SLOT_BYPRODUCT, recipe.byproduct()))) {
            mergeResultIntoSlot(SLOT_BYPRODUCT, recipe.byproduct());
            runs = 0;
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineRefinery");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RefineryMenu(RefineryMenu.Kind.REFINERY, containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveTankData(tag, registries);
        tag.putInt("runs", runs);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        runs = tag.getInt("runs");
    }
}
