package com.hbm.blockentity;

import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.menu.LiquidConverterMenu;
import com.hbm.recipe.FluidToItemRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Turns fluids into items. */
public final class SolidifierBlockEntity extends AbstractLiquidConverterBlockEntity {
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(tank), List.of());
    @Nullable
    private FluidToItemRecipe recipe;

    public SolidifierBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_SOLIDIFIER.get(), pos, blockState, 100);
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public void serverTick() {
        recipe = FluidToItemRecipe.Kind.SOLIDIFYING.find(level, tank.getFluid());
        tickConversion();
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && recipe.fluid().test(tank.getFluid());
    }

    @Override
    protected boolean hasOutputSpace() {
        return canMergeResultIntoSlot(SLOT_ITEM, recipe.result());
    }

    @Override
    protected void finishJob() {
        tank.drain(recipe.fluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        mergeResultIntoSlot(SLOT_ITEM, recipe.result());
    }

    @Override
    protected boolean isFluidUseful(FluidStack fluid) {
        return FluidToItemRecipe.Kind.SOLIDIFYING.find(level, fluid) != null;
    }

    @Override
    protected boolean isIngredient(ItemStack stack) {
        return false;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_BATTERY;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_ITEM;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineSolidifier");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LiquidConverterMenu(LiquidConverterMenu.Kind.SOLIDIFIER, containerId, inventory, this, menuData);
    }
}
