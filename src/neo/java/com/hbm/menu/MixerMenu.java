package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.MixerBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.recipe.MixingRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class MixerMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_NEXT = 0;
    public static final int BUTTON_PREVIOUS = 1;
    private static final int TANKS = 3;

    public MixerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(MixerBlockEntity.SLOT_COUNT), new SimpleContainerData(MixerBlockEntity.dataCount(TANKS)));
    }

    public MixerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_MIXER.get(), containerId, playerInventory, container, MixerBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.MACHINE_MIXER);
        addSlot(new FilteredSlot(container, MixerBlockEntity.SLOT_BATTERY, 23, 77, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, MixerBlockEntity.SLOT_INPUT, 43, 77, stack -> MixerBlockEntity.isIngredient(getRecipe(), stack)));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, MixerBlockEntity.UPGRADE_START + i, 137, 24 + 18 * i, MachineUpgrades::isUpgrade));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    /** The recipe that the player chose. */
    @Nullable
    public MixingRecipe getRecipe() {
        List<RecipeHolder<MixingRecipe>> recipes = MixerBlockEntity.recipes(playerInventory.player.level());
        int number = getOption();
        return number == 0 || number > recipes.size() ? null : recipes.get(number - 1).value();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if ((button == BUTTON_NEXT || button == BUTTON_PREVIOUS) && getMenuContainer() instanceof MixerBlockEntity mixer) {
            mixer.cycleRecipe(button == BUTTON_NEXT ? 1 : -1);
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
