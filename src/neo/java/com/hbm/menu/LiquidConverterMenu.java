package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractLiquidConverterBlockEntity;
import com.hbm.blockentity.LiquefactorBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** For the liquefactor and the solidifier. */
public final class LiquidConverterMenu extends AbstractPoweredMachineMenu {
    public enum Kind {
        LIQUEFACTOR,
        SOLIDIFIER
    }

    private final Kind kind;

    public LiquidConverterMenu(Kind kind, int containerId, Inventory playerInventory) {
        this(
            kind, containerId, playerInventory, new SimpleContainer(AbstractLiquidConverterBlockEntity.SLOT_COUNT),
            new SimpleContainerData(AbstractLiquidConverterBlockEntity.dataCount(1))
        );
    }

    public LiquidConverterMenu(Kind kind, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(
            (kind == Kind.LIQUEFACTOR ? HbmMenuTypes.MACHINE_LIQUEFACTOR : HbmMenuTypes.MACHINE_SOLIDIFIER).get(),
            containerId, playerInventory, container, AbstractLiquidConverterBlockEntity.SLOT_COUNT, data, 1,
            kind == Kind.LIQUEFACTOR ? HbmBlocks.MACHINE_LIQUEFACTOR : HbmBlocks.MACHINE_SOLIDIFIER
        );
        this.kind = kind;
        addSlot(new FilteredSlot(container, AbstractLiquidConverterBlockEntity.SLOT_BATTERY, 134, 72, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(kind == Kind.LIQUEFACTOR
            ? new FilteredSlot(container, AbstractLiquidConverterBlockEntity.SLOT_ITEM, 35, 54, stack -> LiquefactorBlockEntity.isIngredient(playerInventory.player.level(), stack))
            : new OutputSlot(container, AbstractLiquidConverterBlockEntity.SLOT_ITEM, 71, 54));
        for (int i = 0; i < 2; i++) {
            addSlot(new FilteredSlot(container, AbstractLiquidConverterBlockEntity.UPGRADE_START + i, 98, 36 + 18 * i, AbstractLiquidConverterBlockEntity::isUpgrade));
        }
        addPlayerInventorySlots(8, 122);
        addDataSlots(data);
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
