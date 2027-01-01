package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.menu.RefineryMenu;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Improves light oil products. The catalytic converter in it does not wear out. */
public final class CatalyticReformerBlockEntity extends AbstractRefineryBlockEntity {
    public static final int SLOT_SPENT_BATTERY = 9;
    public static final int SLOT_CATALYST = 10;
    public static final int SLOT_COUNT = 11;

    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(1, 0, -2, Direction.NORTH),
        new MachinePort(-1, 0, -2, Direction.NORTH),
        new MachinePort(1, 0, 2, Direction.SOUTH),
        new MachinePort(-1, 0, 2, Direction.SOUTH),
        new MachinePort(3, 0, 0, Direction.EAST),
        new MachinePort(-3, 0, 0, Direction.WEST)
    );

    public CatalyticReformerBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_CATALYTIC_REFORMER.get(), pos, blockState, FluidProcessRecipe.Kind.REFORMING, false,
            SLOT_COUNT, 1_000_000, 20_000, 1
        );
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    protected boolean tickExtraSlots() {
        return moveSpentBattery(SLOT_SPENT_BATTERY);
    }

    @Override
    protected boolean hasInputs() {
        return super.hasInputs() && isCatalyst(items.get(SLOT_CATALYST));
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot != SLOT_CATALYST && super.canExtract(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_CATALYST ? isCatalyst(stack) : super.canPlaceItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.catalyticReformer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new RefineryMenu(RefineryMenu.Kind.CATALYTIC_REFORMER, containerId, inventory, this, menuData);
    }
}
