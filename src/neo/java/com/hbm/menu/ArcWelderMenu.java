package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.ArcWelderBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.WeldingRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class ArcWelderMenu extends AbstractPoweredMachineMenu {
    public ArcWelderMenu(int containerId, Inventory playerInventory) {
        this(
            containerId, playerInventory, new SimpleContainer(ArcWelderBlockEntity.SLOT_COUNT),
            new SimpleContainerData(ArcWelderBlockEntity.dataCount(1))
        );
    }

    public ArcWelderMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            HbmMenuTypes.MACHINE_ARC_WELDER.get(), containerId, playerInventory, container,
            ArcWelderBlockEntity.SLOT_COUNT, data, 1, HbmBlocks.MACHINE_ARC_WELDER
        );
        addSlot(new FilteredSlot(container, ArcWelderBlockEntity.SLOT_BATTERY, 152, 72, HbmEnergyHelper::canDischargeIntoMachine));
        for (int i = 0; i < WeldingRecipe.SLOTS; i++) {
            addSlot(new FilteredSlot(
                container, ArcWelderBlockEntity.INPUT_START + i, 17 + i * 18, 36,
                stack -> ArcWelderBlockEntity.isIngredient(playerInventory.player.level(), stack)
            ));
        }
        addSlot(new OutputSlot(container, ArcWelderBlockEntity.SLOT_OUTPUT, 107, 36));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, ArcWelderBlockEntity.UPGRADE_START + i, 89 + i * 18, 63, MachineUpgrades::isUpgrade));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToBatterySlot(stack)
            || moveToRange(stack, ArcWelderBlockEntity.INPUT_START, ArcWelderBlockEntity.INPUT_END)
            || moveToRange(stack, ArcWelderBlockEntity.UPGRADE_START, ArcWelderBlockEntity.SLOT_COUNT);
    }
}
