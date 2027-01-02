package com.hbm.blockentity;

import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.menu.WasteDrumMenu;
import com.hbm.rbmk.RBMKFuel;
import com.hbm.rbmk.RBMKFuelState;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Cools down spent fuel. The more of its sides touch water, the faster it is. */
public final class WasteDrumBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_COUNT = 12;
    private static final int WATER_INTERVAL = 20;
    private static final double POOL_TEMPERATURE = 20.0D;
    /** How fast a fuel rod cools here, compared to one that sits in a reactor column. */
    private static final double ROD_COOLING = 0.025D;
    private static final double COLD_ROD = 50.0D;

    private int wetSides = -1;

    public WasteDrumBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_WASTE_DRUM.get(), pos, blockState, SLOT_COUNT, 0);
    }

    public static boolean accepts(@Nullable Level level, ItemStack stack) {
        return stack.getItem() instanceof RBMKFuelRodItem || ConversionRecipe.isIngredient(level, ConversionRecipe.Kind.WASTE_COOLING, stack);
    }

    @Override
    public void serverTick() {
        if (wetSides < 0 || level.getGameTime() % WATER_INTERVAL == 0L) {
            wetSides = 0;
            for (Direction side : Direction.values()) {
                if (level.getFluidState(worldPosition.relative(side)).is(FluidTags.WATER)) {
                    wetSides++;
                }
            }
        }
        if (wetSides == 0) {
            return;
        }
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = items.get(slot);
            if (stack.getItem() instanceof RBMKFuelRodItem rod) {
                coolRod(rod, stack);
            } else if (!stack.isEmpty()) {
                coolWaste(slot, stack);
            }
        }
    }

    private void coolRod(RBMKFuelRodItem rod, ItemStack stack) {
        RBMKFuel fuel = rod.fuel();
        RBMKFuelState state = rod.state(stack);
        if (state.coreHeat() > POOL_TEMPERATURE || state.hullHeat() > POOL_TEMPERATURE) {
            RBMKFuelRodItem.setState(stack, fuel.provideHeat(fuel.diffuseHeat(state, ROD_COOLING), POOL_TEMPERATURE, ROD_COOLING).state());
            setChanged();
        }
    }

    private void coolWaste(int slot, ItemStack stack) {
        level.getRecipeManager().getRecipeFor(ConversionRecipe.Kind.WASTE_COOLING.type(), new SingleRecipeInput(stack), level).ifPresent(recipe -> {
            if (level.random.nextInt(Math.max(1, recipe.value().cost() / wetSides)) == 0) {
                items.set(slot, recipe.value().result().copy());
                setChanged();
            }
        });
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    /** Hot things stay in. */
    @Override
    protected boolean canExtract(int slot) {
        ItemStack stack = items.get(slot);
        if (stack.getItem() instanceof RBMKFuelRodItem rod) {
            RBMKFuelState state = rod.state(stack);
            return state.coreHeat() < COLD_ROD && state.hullHeat() < COLD_ROD;
        }
        return !accepts(level, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(level, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.wasteDrum");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new WasteDrumMenu(containerId, inventory, this);
    }
}
