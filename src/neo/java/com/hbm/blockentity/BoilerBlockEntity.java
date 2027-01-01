package com.hbm.blockentity;

import com.hbm.menu.BoilerMenu;
import com.hbm.recipe.BoilingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Burns furnace fuel, each piece for a quarter of the time it lasts in a furnace. */
public final class BoilerBlockEntity extends AbstractBoilerBlockEntity {
    public static final int TANK_CAPACITY = 8_000;
    public static final int MAX_HEAT = 50_000;
    private static final int HEAT_PER_TICK = 50;

    public BoilerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_BOILER.get(), pos, blockState, 0, TANK_CAPACITY, MAX_HEAT, 15, 25);
    }

    /** The menu's progress is the fuel that is left to burn. */
    @Override
    protected int burn(@Nullable BoilingRecipe recipe) {
        int gained = 0;
        if (progress > 0) {
            progress--;
            gained = HEAT_PER_TICK;
        }
        ItemStack fuel = items.get(SLOT_HEATING);
        int burnTime = fuel.getBurnTime(RecipeType.SMELTING) / 4;
        if (progress == 0 && burnTime > 0) {
            progress = burnTime;
            ItemStack remainder = fuel.getCraftingRemainingItem();
            fuel.shrink(1);
            if (fuel.isEmpty()) {
                items.set(SLOT_HEATING, remainder);
            }
            setChanged();
        }
        return gained;
    }

    @Override
    protected boolean isHeating() {
        return progress > 0;
    }

    @Override
    protected boolean canHeatWith(ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    @Override
    protected BoilerMenu.Kind menuKind() {
        return BoilerMenu.Kind.FUEL;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineBoiler");
    }
}
