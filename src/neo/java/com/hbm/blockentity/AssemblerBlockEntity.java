package com.hbm.blockentity;

import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.menu.AssemblerMenu;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.recipe.IngredientMatcher;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AssemblerBlockEntity extends AbstractTemplateMachineBlockEntity {
    public static final int SLOT_OUTPUT = 5;
    public static final int INPUT_START = 6;
    public static final int INPUT_END = INPUT_START + AssemblerRecipe.MAX_INGREDIENTS;
    public static final int SLOT_COUNT = INPUT_END;

    @Nullable
    private AssemblerRecipe recipe;
    /** What the machine is set to make; kept on the client too, where it is shown on the table. */
    private ItemStack product = ItemStack.EMPTY;

    public AssemblerBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_ASSEMBLER.get(), pos, blockState, SLOT_COUNT, INPUT_START, INPUT_END,
            RIGHT_CONTAINER, LEFT_CONTAINER, HbmItems.METEORITE_SWORD_ALLOYED, HbmItems.METEORITE_SWORD_MACHINED
        );
    }

    public ItemStack getProduct() {
        return product;
    }

    @Override
    public void serverTick() {
        recipe = AssemblyTemplateItem.getRecipe(items.get(SLOT_TEMPLATE), level.getRecipeManager());
        applyUpgrades(recipe == null ? 0 : recipe.duration());
        setProduct(recipe == null ? ItemStack.EMPTY : recipe.result());
        tickJob();
        exchangeWithContainers();
    }

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() instanceof AssemblyTemplateItem;
    }

    @Override
    protected List<SizedIngredient> ingredients() {
        return recipe == null ? List.of() : recipe.sizedIngredients();
    }

    @Override
    protected boolean isOutput(int slot) {
        return slot == SLOT_OUTPUT;
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null && IngredientMatcher.findConsumption(recipe.sizedIngredients(), inputs()) != null;
    }

    @Override
    protected boolean hasOutputSpace() {
        return canMergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
    }

    @Override
    protected void finishJob() {
        takeIngredients();
        mergeResultIntoSlot(SLOT_OUTPUT, recipe.result().copy());
    }

    private void setProduct(ItemStack newProduct) {
        if (!ItemStack.isSameItemSameComponents(product, newProduct)) {
            product = newProduct.copyWithCount(1);
            syncToClients();
        }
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
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("product", product.saveOptional(registries));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        product = ItemStack.parseOptional(registries, tag.getCompound("product"));
    }
}
