package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.SolderingStationBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.SolderingRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class SolderingStationMenu extends AbstractPoweredMachineMenu {
    public static final int BUTTON_FLUID_RECIPES_ONLY = 0;

    public SolderingStationMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(SolderingStationBlockEntity.SLOT_COUNT),
            new SimpleContainerData(SolderingStationBlockEntity.dataCount(1))
        );
    }

    public SolderingStationMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_SOLDERING_STATION.get(), containerId, playerInventory, container,
            SolderingStationBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_SOLDERING_STATION
        );
        addSlot(new FilteredSlot(container, SolderingStationBlockEntity.SLOT_BATTERY, 152, 72, HbmEnergyHelper::canDischargeIntoMachine));
        for (int i = 0; i < SolderingRecipe.SLOTS; i++) {
            int input = i;
            addSlot(new FilteredSlot(
                container, SolderingStationBlockEntity.INPUT_START + i, 17 + i % 3 * 18, 18 + i / 3 * 18,
                stack -> SolderingStationBlockEntity.isIngredient(playerInventory.player.level(), input, stack)
            ));
        }
        addSlot(new OutputSlot(container, SolderingStationBlockEntity.SLOT_OUTPUT, 107, 27));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, SolderingStationBlockEntity.UPGRADE_START + i, 89 + i * 18, 63, MachineUpgrades::isUpgrade));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    /** Components, board and solder each have slots of their own. */
    public static int groupOf(int slot) {
        int input = slot - SolderingStationBlockEntity.INPUT_START;
        return input < SolderingRecipe.COMPONENT_SLOTS ? 0 : input < SolderingRecipe.COMPONENT_SLOTS + SolderingRecipe.BOARD_SLOTS ? 1 : 2;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == BUTTON_FLUID_RECIPES_ONLY && getMenuContainer() instanceof SolderingStationBlockEntity station) {
            station.toggleFluidRecipesOnly();
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    /** Upgrades are also ingredients, so the slots that take them as such come first. */
    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToBatterySlot(stack)
            || moveToRange(stack, SolderingStationBlockEntity.INPUT_START, SolderingStationBlockEntity.INPUT_END)
            || moveToRange(stack, SolderingStationBlockEntity.UPGRADE_START, SolderingStationBlockEntity.SLOT_COUNT);
    }
}
