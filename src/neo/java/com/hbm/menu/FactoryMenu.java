package com.hbm.menu;

import com.hbm.blockentity.FactoryCoreBlockEntity;
import com.hbm.factory.FactoryTier;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public final class FactoryMenu extends AbstractPoweredMachineMenu {
    private static final int SLOT_SIZE = 18;
    private static final int ROWS = 2;

    private final FactoryTier tier;

    private FactoryMenu(int containerId, Inventory playerInventory, FactoryTier tier) {
        this(
            containerId, playerInventory, new SimpleContainer(FactoryCoreBlockEntity.slotCount(tier)),
            new SimpleContainerData(FactoryCoreBlockEntity.dataCount(0)), tier
        );
    }

    public static FactoryMenu titanium(int containerId, Inventory playerInventory) {
        return new FactoryMenu(containerId, playerInventory, FactoryTier.TITANIUM);
    }

    public static FactoryMenu advanced(int containerId, Inventory playerInventory) {
        return new FactoryMenu(containerId, playerInventory, FactoryTier.ADVANCED);
    }

    public FactoryMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, FactoryTier tier) {
        super(type(tier), containerId, playerInventory, container, FactoryCoreBlockEntity.slotCount(tier), data, 0, HbmBlocks.FACTORY_TITANIUM_CORE, HbmBlocks.FACTORY_ADVANCED_CORE);
        this.tier = tier;
        Level level = playerInventory.player.level();
        int columns = tier.lanes() / ROWS;
        int slot = 0;
        for (int column = 0; column < FactoryCoreBlockEntity.QUEUE; column++) {
            addSlot(new FilteredSlot(container, slot++, 8 + column * SLOT_SIZE, 18, stack -> isSmeltable(level, stack)));
        }
        for (int lane = 0; lane < tier.lanes(); lane++) {
            addSlot(new FilteredSlot(container, slot++, 8 + lane / ROWS * SLOT_SIZE, 54 + lane % ROWS * SLOT_SIZE, stack -> isSmeltable(level, stack)));
        }
        for (int lane = 0; lane < tier.lanes(); lane++) {
            addSlot(new OutputSlot(container, slot++, 152 - (columns - 1 - lane / ROWS) * SLOT_SIZE, 54 + lane % ROWS * SLOT_SIZE));
        }
        for (int column = 0; column < FactoryCoreBlockEntity.QUEUE; column++) {
            addSlot(new OutputSlot(container, slot++, 8 + column * SLOT_SIZE, 108));
        }
        addSlot(new FilteredSlot(container, slot, 44, 72, stack -> stack.is(tier.cluster())));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    private static MenuType<FactoryMenu> type(FactoryTier tier) {
        return tier == FactoryTier.TITANIUM ? HbmMenuTypes.FACTORY_TITANIUM.get() : HbmMenuTypes.FACTORY_ADVANCED.get();
    }

    private static boolean isSmeltable(Level level, ItemStack stack) {
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level).isPresent();
    }

    public FactoryTier getTier() {
        return tier;
    }

    public int getSpeed() {
        return getOption();
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
