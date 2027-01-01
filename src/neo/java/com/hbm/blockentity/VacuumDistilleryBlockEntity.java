package com.hbm.blockentity;

import com.hbm.menu.RefineryMenu;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/** Gets more valuable products out of cold oil than the refinery does, for much more power. */
public final class VacuumDistilleryBlockEntity extends AbstractRefineryBlockEntity {
    public static final int SLOT_SPENT_BATTERY = 11;
    public static final int SLOT_COUNT = 12;

    public VacuumDistilleryBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_VACUUM_DISTILL.get(), pos, blockState, FluidProcessRecipe.Kind.VACUUM_DISTILLING, false,
            SLOT_COUNT, 1_000_000, 10_000, 1
        );
    }

    @Override
    protected boolean tickExtraSlots() {
        return moveSpentBattery(SLOT_SPENT_BATTERY);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.vacuumDistill");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RefineryMenu(RefineryMenu.Kind.VACUUM_DISTILLERY, containerId, inventory, this, menuData);
    }
}
