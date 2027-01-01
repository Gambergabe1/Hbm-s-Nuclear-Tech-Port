package com.hbm.blockentity;

import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.LiquidConverterMenu;
import com.hbm.recipe.LiquefyingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Turns items into fluids. */
public final class LiquefactorBlockEntity extends AbstractLiquidConverterBlockEntity {
    private static final int PUMP_INTERVAL = 10;

    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(), List.of(tank));
    @Nullable
    private RecipeHolder<LiquefyingRecipe> recipe;

    public LiquefactorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_LIQUEFACTOR.get(), pos, blockState, 200);
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    public static boolean isIngredient(@Nullable Level level, ItemStack stack) {
        return level != null && !stack.isEmpty()
            && level.getRecipeManager().getRecipeFor(HbmRecipeSerializers.LIQUEFYING_TYPE.get(), new SingleRecipeInput(stack), level).isPresent();
    }

    @Override
    public void serverTick() {
        ItemStack input = items.get(SLOT_ITEM);
        recipe = input.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.LIQUEFYING_TYPE.get(), new SingleRecipeInput(input), level, recipe)
            .orElse(null);
        tickConversion();
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, tank);
        }
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null;
    }

    @Override
    protected boolean hasOutputSpace() {
        return tank.fill(recipe.value().result(), IFluidHandler.FluidAction.SIMULATE) == recipe.value().result().getAmount();
    }

    @Override
    protected void finishJob() {
        tank.fill(recipe.value().result(), IFluidHandler.FluidAction.EXECUTE);
        items.get(SLOT_ITEM).shrink(1);
    }

    @Override
    protected boolean isIngredient(ItemStack stack) {
        return isIngredient(level, stack);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot <= SLOT_ITEM;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineLiquefactor");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LiquidConverterMenu(LiquidConverterMenu.Kind.LIQUEFACTOR, containerId, inventory, this, menuData);
    }
}
